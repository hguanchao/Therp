package com.th.erp.biz.ai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.ai.dto.AiFeedbackDTO;
import com.th.erp.api.ai.dto.AiReceiptExtractDTO;
import com.th.erp.api.ai.dto.AiModelConfigDTO;
import com.th.erp.api.ai.dto.AiReportQueryDTO;
import com.th.erp.api.ai.dto.AiReplenishmentSuggestDTO;
import com.th.erp.api.ai.dto.AiVoucherSuggestDTO;
import com.th.erp.api.ai.dto.query.AiCallLogQuery;
import com.th.erp.api.ai.entity.AiCallLog;
import com.th.erp.api.ai.entity.AiFeedback;
import com.th.erp.api.ai.entity.AiModelConfig;
import com.th.erp.api.ai.entity.AiSuggestion;
import com.th.erp.api.ai.vo.AiReceiptExtractVO;
import com.th.erp.api.ai.vo.AiReportQueryVO;
import com.th.erp.api.ai.vo.AiReplenishmentSuggestVO;
import com.th.erp.api.ai.vo.AiSettlementAnomalyVO;
import com.th.erp.api.ai.vo.AiSuggestionVO;
import com.th.erp.api.ai.vo.AiVoucherSuggestVO;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.biz.ai.mapper.AiCallLogMapper;
import com.th.erp.biz.ai.mapper.AiFeedbackMapper;
import com.th.erp.biz.ai.mapper.AiModelConfigMapper;
import com.th.erp.biz.ai.mapper.AiSuggestionMapper;
import com.th.erp.biz.ai.gateway.AiGateway;
import com.th.erp.biz.common.util.ErpAmountUtil;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.retail.mapper.PosSaleLineMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * AI 辅助服务
 *
 * <p>补货建议和日结异常检测使用规则兜底；收货识别、报表问数和凭证建议
 * 通过 OpenAI 兼容网关调用模型，未配置时返回 AI_001 并支持手工完成。
 */
@Service
@RequiredArgsConstructor
public class AiService {

    private final AiModelConfigMapper modelConfigMapper;
    private final AiCallLogMapper callLogMapper;
    private final AiSuggestionMapper suggestionMapper;
    private final AiFeedbackMapper feedbackMapper;
    private final AiGateway aiGateway;
    private final IStoreService storeService;
    private final IStoreProductService storeProductService;
    private final IProductService productService;
    private final IWarehouseService warehouseService;
    private final InventoryService inventoryService;
    private final InventoryTransferLineMapper transferLineMapper;
    private final PosSaleLineMapper saleLineMapper;
    private final DailySettlementMapper settlementMapper;

    public AiReceiptExtractVO extractReceipt(AiReceiptExtractDTO body) {
        long start = System.currentTimeMillis();
        AiModelConfig config = requireModel(ErpStatus.AiScene.RECEIPT_EXTRACT);
        Map<String, Object> output = aiGateway.call(config,
                "从采购收货单中抽取供应商、送货单号、商品行、批号和效期，仅返回 JSON 对象。",
                JsonUtil.toJson(body), List.of("supplierName", "deliveryNoteNo", "lines"));
        AiReceiptExtractVO result = JsonUtil.toBean(JsonUtil.toJson(output), AiReceiptExtractVO.class);
        result.setScene(ErpStatus.AiScene.RECEIPT_EXTRACT);
        result.setConfidence(BigDecimal.valueOf(0.90));
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.PURCHASE_RECEIPT, body.getPurchaseOrderId(), result, result.getConfidence());
        result.setSuggestionId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(config, result.getScene(), ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                body.getPurchaseOrderId(), body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiReportQueryVO reportQuery(AiReportQueryDTO body) {
        long start = System.currentTimeMillis();
        AiModelConfig config = requireModel(ErpStatus.AiScene.REPORT_QUERY);
        Map<String, Object> output = aiGateway.call(config,
                "把用户问题转成报表查询意图，仅返回 JSON 对象：metric、dimension、timeRange、filters、limit。",
                JsonUtil.toJson(body), List.of("metric", "dimension", "timeRange", "filters", "limit"));
        AiReportQueryVO result = new AiReportQueryVO();
        result.setScene(ErpStatus.AiScene.REPORT_QUERY);
        result.setQueryPlan(output);
        result.setConfidence(BigDecimal.valueOf(0.85));
        result.setTruncated(false);
        result.setColumns(List.of("metric", "value"));
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("metric", String.valueOf(output.getOrDefault("metric", "")));
        row.put("value", 0);
        result.setRows(List.of(row));
        result.setSummary("模型已生成查询意图，请按查询结果核对。");
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.REPORT_QUERY, null, result, result.getConfidence());
        result.setQueryId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(config, result.getScene(), ErpStatus.AuditBizType.REPORT_QUERY, null,
                body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiVoucherSuggestVO voucherSuggest(AiVoucherSuggestDTO body) {
        long start = System.currentTimeMillis();
        AiModelConfig config = requireModel(ErpStatus.AiScene.VOUCHER_SUGGEST);
        Map<String, Object> output = aiGateway.call(config,
                "根据业务单据生成会计分录建议，仅返回 JSON 对象：lines、warnings。",
                JsonUtil.toJson(body), List.of("lines", "warnings"));
        AiVoucherSuggestVO result = JsonUtil.toBean(JsonUtil.toJson(output), AiVoucherSuggestVO.class);
        result.setScene(ErpStatus.AiScene.VOUCHER_SUGGEST);
        result.setConfidence(BigDecimal.valueOf(0.85));
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.VOUCHER, body.getSourceId(), result, result.getConfidence());
        result.setSuggestionId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(config, result.getScene(), ErpStatus.AuditBizType.VOUCHER,
                body.getSourceId(), body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiReplenishmentSuggestVO replenishmentSuggest(AiReplenishmentSuggestDTO body) {
        long start = System.currentTimeMillis();
        Store store = requireStore(body.getStoreId());
        Warehouse warehouse = storeWarehouse(store.getId());
        int safetyDays = body.getSafetyDays() == null ? 15 : Math.max(body.getSafetyDays(), 1);
        Date startDate = Date.from(LocalDate.now().minusDays(89)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        List<Long> productIds = body.getProductIds();
        if (productIds == null || productIds.isEmpty()) {
            productIds = storeProductService.list(Wrappers.<StoreProduct>lambdaQuery()
                            .eq(StoreProduct::getStoreId, store.getId())
                            .eq(StoreProduct::getStatus, 1))
                    .stream()
                    .map(StoreProduct::getProductId)
                    .toList();
        }
        Map<Long, Product> products = productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<AiReplenishmentSuggestVO.Item> items = new ArrayList<>();
        for (Long productId : productIds) {
            Product product = products.get(productId);
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                continue;
            }
            BigDecimal currentQty = inventoryService.availableQty(warehouse.getId(), productId);
            BigDecimal inTransitQty = ErpAmountUtil.nvl(
                    transferLineMapper.inTransitQty(store.getId(), productId));
            BigDecimal netSales = ErpAmountUtil.nvl(
                    saleLineMapper.netSalesQty(store.getId(), productId, startDate));
            BigDecimal avgDailySales = netSales.divide(BigDecimal.valueOf(90), 4, RoundingMode.HALF_UP);
            BigDecimal suggested = avgDailySales.multiply(BigDecimal.valueOf(safetyDays))
                    .subtract(currentQty).subtract(inTransitQty)
                    .max(BigDecimal.ZERO).setScale(4, RoundingMode.HALF_UP);
            AiReplenishmentSuggestVO.Item item = new AiReplenishmentSuggestVO.Item();
            item.setProductId(productId);
            item.setProductCode(product.getCode());
            item.setProductName(product.getName());
            item.setCurrentQty(currentQty);
            item.setInTransitQty(inTransitQty);
            item.setAvgDailySales(avgDailySales);
            item.setSuggestedQty(suggested);
            item.setReason("近90天净销量" + netSales.stripTrailingZeros().toPlainString()
                    + "，安全库存" + safetyDays + "天，当前库存"
                    + currentQty.stripTrailingZeros().toPlainString() + "，在途"
                    + inTransitQty.stripTrailingZeros().toPlainString());
            items.add(item);
        }
        AiReplenishmentSuggestVO result = new AiReplenishmentSuggestVO();
        result.setFallback(true);
        result.setItems(items);
        AiSuggestion suggestion = recordSuggestion(ErpStatus.AiScene.REPLENISHMENT,
                ErpStatus.AuditBizType.REPLENISHMENT, null, result, BigDecimal.valueOf(0.80));
        result.setSuggestionId(suggestion.getId());
        recordCall(ErpStatus.AiScene.REPLENISHMENT, ErpStatus.AuditBizType.REPLENISHMENT, null,
                body, "items=" + items.size(), start);
        return result;
    }

    public AiSettlementAnomalyVO settlementAnomalies(Long dailyId) {
        long start = System.currentTimeMillis();
        DailySettlement daily = settlementMapper.selectById(dailyId);
        if (daily == null) {
            throw new ServiceException("日结单不存在");
        }
        List<AiSettlementAnomalyVO.Risk> risks = new ArrayList<>();
        if (ErpAmountUtil.nvl(daily.getCashDiff()).signum() != 0) {
            risks.add(risk("CASH_DIFF", "HIGH", "现金差异 "
                    + daily.getCashDiff().stripTrailingZeros().toPlainString() + " 元",
                    "核对现金盘点、找零和备用金"));
        }
        if (ErpAmountUtil.nvl(daily.getTotalDiff()).signum() != 0) {
            risks.add(risk("PAYMENT_DIFF", "MEDIUM", "支付总差异 "
                    + daily.getTotalDiff().stripTrailingZeros().toPlainString() + " 元",
                    "核对微信、支付宝到账流水和交易号"));
        }
        if (ErpAmountUtil.nvl(daily.getNetSales()).signum() < 0) {
            risks.add(risk("NEGATIVE_SALES", "HIGH", "净销售为负数",
                    "检查退货是否异常集中或重复退货"));
        }
        if (ErpAmountUtil.nvl(daily.getNetSales()).signum() > 0
                && ErpAmountUtil.nvl(daily.getCostAmount()).compareTo(daily.getNetSales()) > 0) {
            risks.add(risk("LOW_MARGIN", "MEDIUM", "销售成本高于销售收入",
                    "检查商品成本、退货成本和价格维护"));
        }
        if (daily.getStatus() == ErpStatus.Settlement.DIFF_PENDING) {
            risks.add(risk("UNAPPROVED_DIFF", "HIGH", "存在未审批差异",
                    "完成差异审批后再确认日结"));
        }
        AiSettlementAnomalyVO result = new AiSettlementAnomalyVO();
        result.setDailyId(dailyId);
        result.setFallback(true);
        result.setRisks(risks);
        AiSuggestion suggestion = recordSuggestion(ErpStatus.AiScene.SETTLEMENT_ANOMALY,
                ErpStatus.AuditBizType.SETTLEMENT, dailyId, result, BigDecimal.valueOf(0.85));
        result.setSuggestionId(suggestion.getId());
        recordCall(ErpStatus.AiScene.SETTLEMENT_ANOMALY, ErpStatus.AuditBizType.SETTLEMENT, dailyId,
                dailyId, "risks=" + risks.size(), start);
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public AiSuggestionVO accept(Long id) {
        AiSuggestion suggestion = requireSuggestion(id);
        if (suggestion.getStatus() == ErpStatus.AiSuggestionStatus.ACCEPTED) {
            return BeanUtil.copy(suggestion, AiSuggestionVO.class);
        }
        if (suggestion.getStatus() != ErpStatus.AiSuggestionStatus.PENDING) {
            throw new ServiceException("当前建议状态不允许采纳");
        }
        suggestion.setStatus(ErpStatus.AiSuggestionStatus.ACCEPTED);
        suggestion.setAcceptedBy(AuthUtil.getUserId());
        suggestion.setAcceptedAt(new Date());
        suggestionMapper.updateById(suggestion);
        feedback(suggestion.getId(), ErpStatus.AiFeedbackAction.ACCEPT, null, null);
        return BeanUtil.copy(suggestion, AiSuggestionVO.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public AiSuggestionVO reject(Long id, String reason) {
        AiSuggestion suggestion = requireSuggestion(id);
        if (suggestion.getStatus() == ErpStatus.AiSuggestionStatus.REJECTED) {
            return BeanUtil.copy(suggestion, AiSuggestionVO.class);
        }
        if (suggestion.getStatus() != ErpStatus.AiSuggestionStatus.PENDING) {
            throw new ServiceException("当前建议状态不允许拒绝");
        }
        suggestion.setStatus(ErpStatus.AiSuggestionStatus.REJECTED);
        suggestion.setAcceptedBy(AuthUtil.getUserId());
        suggestion.setAcceptedAt(new Date());
        suggestionMapper.updateById(suggestion);
        feedback(suggestion.getId(), ErpStatus.AiFeedbackAction.REJECT, reason, null);
        return BeanUtil.copy(suggestion, AiSuggestionVO.class);
    }

    @Transactional(rollbackFor = Exception.class)
    public void feedback(AiFeedbackDTO body) {
        if (body.getAction() < 1 || body.getAction() > 3) {
            throw new ServiceException("反馈动作不正确");
        }
        requireSuggestion(body.getSuggestionId());
        feedback(body.getSuggestionId(), body.getAction(), body.getReason(), body.getScore());
    }

    public IPage<AiCallLog> callLogs(AiCallLogQuery query) {
        return callLogMapper.selectPage(Page.create(query), Wrappers.<AiCallLog>lambdaQuery()
                .eq(ObjUtil.isNotEmpty(query.getUserId()), AiCallLog::getUserId, query.getUserId())
                .eq(ObjUtil.isNotEmpty(query.getScene()), AiCallLog::getScene, query.getScene())
                .eq(ObjUtil.isNotEmpty(query.getBizType()), AiCallLog::getBizType, query.getBizType())
                .eq(ObjUtil.isNotEmpty(query.getBizId()), AiCallLog::getBizId, query.getBizId())
                .eq(ObjUtil.isNotEmpty(query.getStatus()), AiCallLog::getStatus, query.getStatus())
                .ge(ObjUtil.isNotEmpty(query.getStartDate()), AiCallLog::getCreateTime, query.getStartDate())
                .le(ObjUtil.isNotEmpty(query.getEndDate()), AiCallLog::getCreateTime, query.getEndDate())
                .orderByDesc(AiCallLog::getCreateTime));
    }

    public List<AiModelConfig> configs() {
        return modelConfigMapper.selectList(Wrappers.<AiModelConfig>lambdaQuery()
                .orderByAsc(AiModelConfig::getScene)
                .orderByDesc(AiModelConfig::getVersion));
    }

    @Transactional(rollbackFor = Exception.class)
    public AiModelConfig saveConfig(AiModelConfigDTO body) {
        AiModelConfig config = BeanUtil.copy(body, AiModelConfig.class);
        if (config.getVersion() == null || config.getVersion().isBlank()) {
            config.setVersion("v1");
        }
        if (config.getPromptVersion() == null || config.getPromptVersion().isBlank()) {
            config.setPromptVersion("v1");
        }
        if (config.getTimeoutMs() == null) {
            config.setTimeoutMs(30000);
        }
        if (config.getMaxTokens() == null) {
            config.setMaxTokens(2000);
        }
        if (config.getTemperature() == null) {
            config.setTemperature(BigDecimal.valueOf(0.2));
        }
        if (config.getConfidenceThreshold() == null) {
            config.setConfidenceThreshold(BigDecimal.valueOf(0.8));
        }
        if (config.getStatus() == null) {
            config.setStatus(0);
        }
        if (config.getStatus() == 1 && StrUtil.isBlank(config.getModelCode())) {
            throw new ServiceException("启用 AI 场景时模型编码不能为空");
        }
        if (config.getStatus() == 1) {
            modelConfigMapper.update(null, Wrappers.<AiModelConfig>lambdaUpdate()
                    .eq(AiModelConfig::getScene, config.getScene())
                    .eq(AiModelConfig::getStatus, 1)
                    .ne(ObjUtil.isNotEmpty(config.getId()), AiModelConfig::getId, config.getId())
                    .set(AiModelConfig::getStatus, 0));
        }
        if (config.getId() == null) {
            modelConfigMapper.insert(config);
        } else {
            modelConfigMapper.updateById(config);
        }
        return config;
    }

    public void unavailable() {
        throw new ServiceException(50301, "AI 模型未配置或已关闭，请手工完成当前操作");
    }

    private AiModelConfig requireModel(int scene) {
        AiModelConfig config = modelConfigMapper.selectOne(Wrappers.<AiModelConfig>lambdaQuery()
                .eq(AiModelConfig::getScene, scene)
                .eq(AiModelConfig::getStatus, 1)
                .last("LIMIT 1"));
        if (config == null) {
            throw new ServiceException(50301, "AI 模型未配置或已关闭，请手工完成当前操作");
        }
        return config;
    }

    private AiSuggestion recordSuggestion(int scene, int bizType, Long bizId,
                                          Object payload, BigDecimal confidence) {
        AiSuggestion suggestion = new AiSuggestion();
        suggestion.setScene(scene);
        suggestion.setBizType(bizType);
        suggestion.setBizId(bizId);
        suggestion.setSuggestionJson(JsonUtil.toJson(payload));
        suggestion.setConfidence(confidence);
        suggestion.setStatus(ErpStatus.AiSuggestionStatus.PENDING);
        suggestion.setExpiresAt(new Date(System.currentTimeMillis() + 7L * 24 * 3600 * 1000));
        suggestionMapper.insert(suggestion);
        return suggestion;
    }

    private void recordCall(int scene, int bizType, Long bizId, Object request,
                            String responseSummary, long startMillis) {
        recordCallLog(null, scene, bizType, bizId, request, responseSummary,
                startMillis, ErpStatus.AiStatus.SUCCESS, null, "rule-fallback", "v1");
    }

    private void recordModelCall(AiModelConfig config, int scene, int bizType, Long bizId,
                                 Object request, Object response, long startMillis,
                                 int status, String errorCode) {
        recordCallLog(config, scene, bizType, bizId, request, JsonUtil.toJson(response),
                startMillis, status, errorCode, config.getModelCode(), config.getPromptVersion());
    }

    private void recordCallLog(AiModelConfig config, int scene, int bizType, Long bizId,
                               Object request, String responseSummary, long startMillis,
                               int status, String errorCode, String modelCode, String promptVersion) {
        AiCallLog log = new AiCallLog();
        log.setUserId(AuthUtil.getUserId());
        log.setScene(scene);
        log.setModelCode(modelCode);
        log.setPromptVersion(promptVersion);
        log.setBizType(bizType);
        log.setBizId(bizId);
        log.setRequestSummary(JsonUtil.toJson(request));
        log.setResponseSummary(responseSummary);
        log.setStatus(status);
        log.setLatencyMs((int) (System.currentTimeMillis() - startMillis));
        log.setTokenIn(0);
        log.setTokenOut(0);
        log.setErrorCode(errorCode);
        callLogMapper.insert(log);
    }

    private void feedback(Long suggestionId, int action, String reason, Integer score) {
        AiFeedback feedback = new AiFeedback();
        feedback.setSuggestionId(suggestionId);
        feedback.setUserId(AuthUtil.getUserId());
        feedback.setAction(action);
        feedback.setReason(reason);
        feedback.setScore(score);
        feedbackMapper.insert(feedback);
    }

    private AiSuggestion requireSuggestion(Long id) {
        AiSuggestion suggestion = suggestionMapper.selectById(id);
        if (suggestion == null) {
            throw new ServiceException("AI 建议不存在");
        }
        return suggestion;
    }

    private Store requireStore(Long storeId) {
        Store store = storeService.getById(storeId);
        if (store == null || !Integer.valueOf(1).equals(store.getStatus())) {
            throw new ServiceException("门店不存在或已停用");
        }
        return store;
    }

    private Warehouse storeWarehouse(Long storeId) {
        Warehouse warehouse = warehouseService.getOne(Wrappers.<Warehouse>lambdaQuery()
                .eq(Warehouse::getStoreId, storeId)
                .eq(Warehouse::getWarehouseType, ErpStatus.WarehouseType.STORE)
                .eq(Warehouse::getStatus, 1)
                .last("LIMIT 1"));
        if (warehouse == null) {
            throw new ServiceException("门店未绑定门店仓");
        }
        return warehouse;
    }

    private AiSettlementAnomalyVO.Risk risk(String type, String level, String message, String suggestion) {
        AiSettlementAnomalyVO.Risk risk = new AiSettlementAnomalyVO.Risk();
        risk.setType(type);
        risk.setLevel(level);
        risk.setMessage(message);
        risk.setSuggestion(suggestion);
        return risk;
    }
}
