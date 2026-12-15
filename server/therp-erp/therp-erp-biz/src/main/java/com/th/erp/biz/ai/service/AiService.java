package com.th.erp.biz.ai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.DateUtil;
import com.th.common.core.utils.JsonUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.core.utils.StrUtil;
import com.th.common.jdbc.provider.Page;
import com.th.common.security.utils.AuthUtil;
import com.th.common.security.model.AuthUser;
import com.th.erp.api.ai.dto.AiFeedbackDTO;
import com.th.erp.api.ai.dto.AiReceiptExtractDTO;
import com.th.erp.api.ai.dto.AiReportQueryDTO;
import com.th.erp.api.ai.dto.AiReplenishmentSuggestDTO;
import com.th.erp.api.ai.dto.AiVoucherSuggestDTO;
import com.th.erp.api.ai.dto.query.AiCallLogQuery;
import com.th.erp.api.ai.entity.AiCallLog;
import com.th.erp.api.ai.entity.AiFeedback;
import com.th.erp.api.ai.entity.AiSuggestion;
import com.th.erp.api.ai.vo.AiReceiptExtractVO;
import com.th.erp.api.ai.vo.AiReportQueryVO;
import com.th.erp.api.ai.vo.AiReplenishmentSuggestVO;
import com.th.erp.api.ai.vo.AiSettlementAnomalyVO;
import com.th.erp.api.ai.vo.AiSuggestionVO;
import com.th.erp.api.ai.vo.AiVoucherSuggestVO;
import com.th.erp.api.ai.vo.AiFeedbackStatsVO;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.masterdata.entity.Product;
import com.th.erp.api.masterdata.entity.Store;
import com.th.erp.api.masterdata.entity.StoreProduct;
import com.th.erp.api.masterdata.entity.Warehouse;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.reporting.service.ReportService;
import com.th.erp.api.reporting.dto.ReportQuery;
import com.th.erp.biz.ai.mapper.AiCallLogMapper;
import com.th.erp.biz.ai.mapper.AiFeedbackMapper;
import com.th.erp.biz.ai.mapper.AiSuggestionMapper;
import com.th.erp.biz.ai.gateway.AiGateway;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.retail.mapper.PosSaleLineMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    private static final String AI_PROMPT_VERSION = "v1";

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
    private final DataScopeService dataScopeService;
    private final ReportService reportService;

    @Value("${spring.ai.openai.chat.model:}")
    private String modelCode;

    public AiReceiptExtractVO extractReceipt(AiReceiptExtractDTO body) {
        return extractReceipt(body, null, null, null);
    }

    private AiReceiptExtractVO extractReceipt(AiReceiptExtractDTO body, byte[] fileData,
                                              String contentType, String fileName) {
        long start = System.currentTimeMillis();
        requireAiConfigured();
        Map<String, Object> output = aiGateway.call(
                "从采购收货单中抽取供应商、送货单号、商品行、批号和效期，仅返回 JSON 对象。",
                JsonUtil.toJson(body), List.of("supplierName", "deliveryNoteNo", "lines"),
                fileData, contentType, fileName);
        AiReceiptExtractVO result = JsonUtil.toBean(JsonUtil.toJson(output), AiReceiptExtractVO.class);
        result.setScene(ErpStatus.AiScene.RECEIPT_EXTRACT);
        result.setConfidence(BigDecimal.valueOf(0.90));
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.PURCHASE_RECEIPT, body.getPurchaseOrderId(), result, result.getConfidence());
        result.setSuggestionId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(result.getScene(), ErpStatus.AuditBizType.PURCHASE_RECEIPT,
                body.getPurchaseOrderId(), body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiReceiptExtractVO extractReceipt(MultipartFile file, Long purchaseOrderId) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请上传收货单图片或PDF");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!filename.endsWith(".png") && !filename.endsWith(".jpg") && !filename.endsWith(".jpeg")
                && !filename.endsWith(".pdf")) {
            throw new ServiceException(42201, "仅支持 PNG、JPG 或 PDF 文件");
        }
        AiReceiptExtractDTO body = new AiReceiptExtractDTO();
        body.setPurchaseOrderId(purchaseOrderId);
        body.setDocumentName(filename);
        try {
            return extractReceipt(body, file.getBytes(), resolveContentType(filename, file.getContentType()), filename);
        } catch (Exception e) {
            if (e instanceof ServiceException serviceException) {
                throw serviceException;
            }
            throw new ServiceException(42201, "读取收货单文件失败");
        }
    }

    public AiReportQueryVO reportQuery(AiReportQueryDTO body) {
        long start = System.currentTimeMillis();
        requireAiConfigured();
        Map<String, Object> output = aiGateway.call(
                "把用户问题转成报表查询意图，仅返回 JSON 对象：reportType、companyId、startDate、endDate。reportType只允许1门店销售、2商品销售、6门店毛利。",
                JsonUtil.toJson(body), List.of("reportType", "companyId", "startDate", "endDate"));
        AiReportQueryVO result = new AiReportQueryVO();
        result.setScene(ErpStatus.AiScene.REPORT_QUERY);
        result.setQueryPlan(output);
        result.setConfidence(BigDecimal.valueOf(0.85));
        result.setTruncated(false);
        ReportQuery query = buildReportQuery(output);
        List<Map<String, Object>> rows = queryRows(query);
        if (rows.size() > 100) {
            rows = rows.subList(0, 100);
            result.setTruncated(true);
        }
        result.setColumns(List.of("key", "name", "value"));
        result.setRows(rows);
        result.setSummary("已在授权数据范围内返回只读查询结果。");
        result.setScopeNote("强制注入数据范围：" + query.getAllowedStoreIds() + "，最多返回100行");
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.REPORT_QUERY, null, result, result.getConfidence());
        result.setQueryId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(result.getScene(), ErpStatus.AuditBizType.REPORT_QUERY, null,
                body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiVoucherSuggestVO voucherSuggest(AiVoucherSuggestDTO body) {
        long start = System.currentTimeMillis();
        requireAiConfigured();
        Map<String, Object> output = aiGateway.call(
                "根据业务单据生成会计分录建议，仅返回 JSON 对象：lines、warnings。",
                JsonUtil.toJson(body), List.of("lines", "warnings"));
        AiVoucherSuggestVO result = JsonUtil.toBean(JsonUtil.toJson(output), AiVoucherSuggestVO.class);
        validateVoucherLines(result);
        result.setScene(ErpStatus.AiScene.VOUCHER_SUGGEST);
        result.setConfidence(BigDecimal.valueOf(0.85));
        AiSuggestion suggestion = recordSuggestion(result.getScene(),
                ErpStatus.AuditBizType.VOUCHER, body.getSourceId(), result, result.getConfidence());
        result.setSuggestionId(suggestion.getId());
        result.setStatus(suggestion.getStatus());
        recordModelCall(result.getScene(), ErpStatus.AuditBizType.VOUCHER,
                body.getSourceId(), body, output, start, ErpStatus.AiStatus.SUCCESS, null);
        return result;
    }

    public AiReplenishmentSuggestVO replenishmentSuggest(AiReplenishmentSuggestDTO body) {
        long start = System.currentTimeMillis();
        dataScopeService.requireStore(body.getStoreId());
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
            InventoryTransferLineMapper.TransferLineQuery inTransitQuery =
                    new InventoryTransferLineMapper.TransferLineQuery();
            inTransitQuery.setStoreId(store.getId());
            inTransitQuery.setProductId(productId);
            BigDecimal inTransitQty = AmountUtil.nvl(transferLineMapper.inTransitQty(inTransitQuery));
            PosSaleLineMapper.SaleLineQuery netSalesQuery = new PosSaleLineMapper.SaleLineQuery();
            netSalesQuery.setStoreId(store.getId());
            netSalesQuery.setProductId(productId);
            netSalesQuery.setStartDate(startDate);
            BigDecimal netSales = AmountUtil.nvl(saleLineMapper.netSalesQty(netSalesQuery));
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
        dataScopeService.requireStore(daily.getStoreId());
        List<AiSettlementAnomalyVO.Risk> risks = new ArrayList<>();
        if (AmountUtil.nvl(daily.getCashDiff()).signum() != 0) {
            risks.add(risk("CASH_DIFF", "HIGH", "现金差异 "
                    + daily.getCashDiff().stripTrailingZeros().toPlainString() + " 元",
                    "核对现金盘点、找零和备用金"));
        }
        if (AmountUtil.nvl(daily.getTotalDiff()).signum() != 0) {
            risks.add(risk("PAYMENT_DIFF", "MEDIUM", "支付总差异 "
                    + daily.getTotalDiff().stripTrailingZeros().toPlainString() + " 元",
                    "核对微信、支付宝到账流水和交易号"));
        }
        if (AmountUtil.nvl(daily.getNetSales()).signum() < 0) {
            risks.add(risk("NEGATIVE_SALES", "HIGH", "净销售为负数",
                    "检查退货是否异常集中或重复退货"));
        }
        if (AmountUtil.nvl(daily.getNetSales()).signum() > 0
                && AmountUtil.nvl(daily.getCostAmount()).compareTo(daily.getNetSales()) > 0) {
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

    public AiFeedbackStatsVO feedbackStats() {
        return new AiFeedbackStatsVO(
                suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                        .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.PENDING)),
                suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                        .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.ACCEPTED)),
                suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                        .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.REJECTED)));
    }

    public void unavailable() {
        throw new ServiceException(50301, "AI 模型未配置，请手工完成当前操作");
    }

    private void requireAiConfigured() {
        if (!aiGateway.isConfigured()) {
            unavailable();
        }
    }

    private ReportQuery buildReportQuery(Map<String, Object> output) {
        ReportQuery query = new ReportQuery();
        int reportType;
        Long companyId;
        try {
            reportType = output.get("reportType") instanceof Number number
                    ? number.intValue() : Integer.parseInt(String.valueOf(output.get("reportType")));
            companyId = output.get("companyId") instanceof Number number
                    ? number.longValue() : Long.parseLong(String.valueOf(output.get("companyId")));
        } catch (Exception e) {
            throw new ServiceException(42201, "AI 问数结果格式不合法");
        }
        if (reportType != ErpStatus.ReportType.STORE_SALES
                && reportType != ErpStatus.ReportType.PRODUCT_SALES
                && reportType != ErpStatus.ReportType.STORE_PROFIT) {
            throw new ServiceException(42202, "当前问数维度不在只读查询白名单内");
        }
        dataScopeService.requireCompanyContext(companyId);
        query.setReportType(reportType);
        query.setCompanyId(companyId);
        try {
            if (output.get("startDate") != null) {
                query.setStartDate(DateUtil.date(LocalDate.parse(String.valueOf(output.get("startDate")))));
            }
            if (output.get("endDate") != null) {
                query.setEndDate(DateUtil.date(LocalDate.parse(String.valueOf(output.get("endDate")))));
            }
        } catch (Exception e) {
            throw new ServiceException(42201, "问数时间范围格式不合法");
        }
        AuthUser user = AuthUtil.getUser();
        query.setAllowedCompanyIds(Set.of(companyId));
        query.setAllowedStoreIds(dataScopeService.isUnrestricted(user)
                ? Set.of() : dataScopeService.accessibleStoreIds(user));
        return query;
    }

    private List<Map<String, Object>> queryRows(ReportQuery query) {
        return switch (query.getReportType()) {
            case ErpStatus.ReportType.STORE_SALES -> reportService.storeSales(query).stream()
                    .map(row -> row(row.getStoreId(), row.getStoreName(), row.getNetSales()))
                    .toList();
            case ErpStatus.ReportType.PRODUCT_SALES -> reportService.productSales(query).stream()
                    .map(row -> row(row.getProductId(), row.getProductName(), row.getNetSales()))
                    .toList();
            case ErpStatus.ReportType.STORE_PROFIT -> reportService.storeProfit(query).stream()
                    .map(row -> row(row.getStoreId(), row.getStoreName(), row.getGrossProfit()))
                    .toList();
            default -> throw new ServiceException(42202, "当前问数维度不在只读查询白名单内");
        };
    }

    private Map<String, Object> row(Object key, Object name, Object value) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("key", key);
        row.put("name", name);
        row.put("value", value);
        return row;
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
        recordCallLog(scene, bizType, bizId, request, responseSummary,
                startMillis, ErpStatus.AiStatus.SUCCESS, null, "rule-fallback", "v1");
    }

    private void recordModelCall(int scene, int bizType, Long bizId, Object request, Object response,
                                 long startMillis, int status, String errorCode) {
        recordCallLog(scene, bizType, bizId, request, JsonUtil.toJson(response),
                startMillis, status, errorCode, modelCode, AI_PROMPT_VERSION);
    }

    private void recordCallLog(int scene, int bizType, Long bizId, Object request, String responseSummary,
                               long startMillis, int status, String errorCode, String modelCode,
                               String promptVersion) {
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
        log.setTraceId(MDC.get("traceId"));
        callLogMapper.insert(log);
    }

    private void validateVoucherLines(AiVoucherSuggestVO result) {
        if (result.getLines() == null || result.getLines().isEmpty()) {
            throw new ServiceException(42201, "AI 凭证建议格式不合法");
        }
        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        for (AiVoucherSuggestVO.Line line : result.getLines()) {
            if (line.getDirection() == null || line.getAmount() == null || line.getAmount().signum() < 0) {
                throw new ServiceException(42201, "AI 凭证建议格式不合法");
            }
            if (line.getDirection() == ErpStatus.AccountDirection.DEBIT) {
                debit = debit.add(line.getAmount());
            } else if (line.getDirection() == ErpStatus.AccountDirection.CREDIT) {
                credit = credit.add(line.getAmount());
            } else {
                throw new ServiceException(42201, "AI 凭证建议格式不合法");
            }
        }
        if (debit.compareTo(credit) != 0) {
            throw new ServiceException(42201, "AI 凭证建议借贷不平衡");
        }
    }

    private String resolveContentType(String filename, String contentType) {
        if (StrUtil.isNotBlank(contentType)) {
            return contentType;
        }
        if (filename.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (filename.endsWith(".png")) {
            return "image/png";
        }
        return "image/jpeg";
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
