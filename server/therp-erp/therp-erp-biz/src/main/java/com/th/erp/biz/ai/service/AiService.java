package com.th.erp.biz.ai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.ai.config.props.AiProperties;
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
import com.th.erp.api.finance.entity.FinAccount;
import com.th.erp.api.inventory.entity.InventoryBalance;
import com.th.erp.api.inventory.entity.InventoryBatch;
import com.th.erp.api.procurement.entity.PurchaseOrder;
import com.th.erp.api.procurement.vo.PurchaseReceiptVO;
import com.th.erp.api.retail.entity.PosSale;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.biz.platform.service.DataScopeService;
import com.th.erp.biz.platform.service.ErpConfigService;
import com.th.erp.biz.reporting.service.ReportService;
import com.th.erp.api.reporting.dto.ReportQuery;
import com.th.erp.biz.ai.mapper.AiCallLogMapper;
import com.th.erp.biz.ai.mapper.AiFeedbackMapper;
import com.th.erp.biz.ai.mapper.AiSuggestionMapper;
import com.th.erp.biz.ai.gateway.AiGateway;
import com.th.erp.biz.ai.model.AiModelResult;
import com.th.erp.biz.common.util.AmountUtil;
import com.th.erp.biz.inventory.service.InventoryService;
import com.th.erp.biz.inventory.mapper.InventoryBatchMapper;
import com.th.erp.biz.finance.mapper.FinAccountMapper;
import com.th.erp.biz.masterdata.service.IProductService;
import com.th.erp.biz.masterdata.service.IStoreProductService;
import com.th.erp.biz.masterdata.service.IStoreService;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import com.th.erp.biz.replenishment.mapper.InventoryTransferLineMapper;
import com.th.erp.biz.procurement.mapper.PurchaseOrderMapper;
import com.th.erp.biz.procurement.service.IPurchaseReceiptService;
import com.th.erp.biz.retail.mapper.PosSaleMapper;
import com.th.erp.biz.retail.mapper.PosSaleLineMapper;
import com.th.erp.biz.settlement.mapper.DailySettlementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;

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
import java.util.HashMap;
import java.util.Objects;
import java.util.Calendar;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Supplier;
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
    private static final String DEFAULT_RECEIPT_EXTRACT_USER_PROMPT =
            "从采购收货单中抽取数据，仅返回 JSON 对象："
                    + "{\"draft\":{\"supplierName\":\"\",\"deliveryNoteNo\":\"\","
                    + "\"lines\":[{\"productCode\":\"\",\"productName\":\"\",\"qty\":0,"
                    + "\"batchNo\":\"\",\"productionDate\":\"yyyy-MM-dd\",\"expiryDate\":\"yyyy-MM-dd\","
                    + "\"fieldConfidence\":{},\"confidence\":0}]},\"warnings\":[]}。"
                    + "无法确认的字段保留空值并降低置信度，不要猜测。";
    private static final String DEFAULT_REPLENISHMENT_USER_PROMPT =
            "根据公式建议和门店销售趋势调整补货量，仅返回 JSON 对象："
                    + "{\"items\":[{\"productId\":0,\"suggestedQty\":0,\"reason\":\"\"}]}。"
                    + "只能调整已有商品，数量不得小于0，必须给出可核对的依据。";
    private static final String DEFAULT_REPORT_QUERY_USER_PROMPT =
            "把用户问题转成报表查询意图，仅返回 JSON 对象：reportType、companyId、startDate、endDate、"
                    + "storeId、productId、category、compareStartDate、compareEndDate、changeThreshold。"
                    + "reportType只允许1门店销售、2商品销售、3门店库存、4补货执行、5日结汇总、6门店毛利。"
                    + "涉及下降/增长百分比时填写对比期compareStartDate、compareEndDate和changeThreshold（百分比数值，如 -10）。";
    private static final String DEFAULT_VOUCHER_SUGGEST_USER_PROMPT =
            "根据业务单据生成会计分录建议，仅返回 JSON 对象：lines、warnings。"
                    + "每行包含 accountCode、accountName、direction（1借2贷）、amount、summary；"
                    + "借贷必须平衡，只能使用该公司已配置的末级科目编码。";

    private final AiCallLogMapper callLogMapper;
    private final AiSuggestionMapper suggestionMapper;
    private final AiFeedbackMapper feedbackMapper;
    private final AiGateway aiGateway;
    private final AiProperties aiProperties;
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
    private final ErpConfigService configService;
    private final PurchaseOrderMapper purchaseOrderMapper;
    private final IPurchaseReceiptService purchaseReceiptService;
    private final FinAccountMapper finAccountMapper;
    private final InventoryBatchMapper batchMapper;
    private final PosSaleMapper posSaleMapper;

    @Value("${spring.ai.openai.chat.model:}")
    private String modelCode;

    public AiReceiptExtractVO extractReceipt(AiReceiptExtractDTO body) {
        return extractReceipt(body, null, null, null);
    }

    private AiReceiptExtractVO extractReceipt(AiReceiptExtractDTO body, byte[] fileData,
                                              String contentType, String fileName) {
        long start = System.currentTimeMillis();
        requireAiEnabled();
        PurchaseOrder order = purchaseOrderMapper.selectById(body.getPurchaseOrderId());
        if (order == null) {
            throw new ServiceException("采购订单不存在");
        }
        dataScopeService.requireCompany(order.getCompanyId());
        AiModelResult.ReceiptExtract output = callModel(ErpStatus.AiScene.RECEIPT_EXTRACT,
                ErpStatus.AuditBizType.PURCHASE_RECEIPT, body.getPurchaseOrderId(), body, start,
                () -> aiGateway.call(
                userPrompt(DEFAULT_RECEIPT_EXTRACT_USER_PROMPT, Map.of(
                        "purchaseOrderId", body.getPurchaseOrderId(),
                        "orderNo", order.getOrderNo(),
                        "documentName", body.getDocumentName() == null ? "" : body.getDocumentName())),
                AiModelResult.ReceiptExtract.class,
                fileData, contentType, fileName));
        AiReceiptExtractVO result = JsonUtil.convert(output, AiReceiptExtractVO.class);
        if (result.getDraft() == null || result.getDraft().getLines() == null
                || result.getDraft().getLines().isEmpty()) {
            throw new ServiceException(42201, "AI 未识别出有效商品明细，请手工录入");
        }
        if (result.getWarnings() == null) {
            result.setWarnings(new ArrayList<>());
        }
        result.setScene(ErpStatus.AiScene.RECEIPT_EXTRACT);
        BigDecimal confidence = null;
        for (AiReceiptExtractVO.Line line : result.getDraft().getLines()) {
            if (line.getConfidence() != null) {
                confidence = confidence == null ? line.getConfidence() : confidence.min(line.getConfidence());
            }
            if (line.getFieldConfidence() != null) {
                for (BigDecimal fieldConfidence : line.getFieldConfidence().values()) {
                    if (fieldConfidence != null) {
                        confidence = confidence == null ? fieldConfidence : confidence.min(fieldConfidence);
                    }
                }
            }
            if (StrUtil.isBlank(line.getProductCode()) && StrUtil.isBlank(line.getProductName())) {
                AiReceiptExtractVO.Warning warning = new AiReceiptExtractVO.Warning();
                warning.setField("draft.lines");
                warning.setCode("UNMATCHED_PRODUCT");
                warning.setMessage("存在无法匹配的商品行，请人工映射商品");
                result.getWarnings().add(warning);
            }
        }
        if (confidence == null) {
            confidence = new BigDecimal("0.90");
        } else if (confidence.signum() == 0) {
            confidence = BigDecimal.valueOf(0.50);
        }
        result.setConfidence(confidence);
        if (confidence.compareTo(new BigDecimal("0.75")) < 0) {
            AiReceiptExtractVO.Warning warning = new AiReceiptExtractVO.Warning();
            warning.setField("draft");
            warning.setCode("LOW_CONFIDENCE");
            warning.setMessage("识别结果包含低置信度字段，请逐项核对后再生成收货草稿");
            result.getWarnings().add(warning);
        }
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
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new ServiceException(42201, "收货单文件不能超过 10MB");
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
        requireAiEnabled();
        AiModelResult.ReportQuery output = callModel(ErpStatus.AiScene.REPORT_QUERY,
                ErpStatus.AuditBizType.REPORT_QUERY, null, body, start,
                () -> aiGateway.call(
                userPrompt(DEFAULT_REPORT_QUERY_USER_PROMPT, body),
                AiModelResult.ReportQuery.class));
        Map<String, Object> queryPlan = JsonUtil.convert(output, new TypeReference<>() {
        });
        AiReportQueryVO result = new AiReportQueryVO();
        result.setScene(ErpStatus.AiScene.REPORT_QUERY);
        result.setQueryPlan(queryPlan);
        result.setConfidence(BigDecimal.valueOf(0.85));
        result.setTruncated(false);
        ReportQuery query = buildReportQuery(queryPlan);
        List<Map<String, Object>> rows = queryRows(query);
        Date compareStart = parseDate(output.getCompareStartDate());
        Date compareEnd = parseDate(output.getCompareEndDate());
        BigDecimal threshold = output.getChangeThreshold();
        if (query.getReportType() == ErpStatus.ReportType.STORE_SALES
                && compareStart != null && compareEnd != null) {
            rows = compareStoreSales(query, compareStart, compareEnd,
                    threshold == null ? BigDecimal.ZERO : threshold);
        }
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
        requireAiEnabled();
        Map<String, Object> context = voucherSourceContext(body);
        Long companyId = Long.valueOf(String.valueOf(context.get("companyId")));
        AiModelResult.VoucherSuggest output = callModel(ErpStatus.AiScene.VOUCHER_SUGGEST,
                ErpStatus.AuditBizType.VOUCHER, body.getSourceId(), context, start,
                () -> aiGateway.call(
                userPrompt(DEFAULT_VOUCHER_SUGGEST_USER_PROMPT, context),
                AiModelResult.VoucherSuggest.class));
        AiVoucherSuggestVO result = JsonUtil.convert(output, AiVoucherSuggestVO.class);
        validateVoucherLines(result, companyId);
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

    private Map<String, Object> voucherSourceContext(AiVoucherSuggestDTO body) {
        Map<String, Object> context = new HashMap<>();
        if (body.getSourceType() == ErpStatus.VoucherSource.PURCHASE_RECEIPT) {
            PurchaseReceiptVO receipt = purchaseReceiptService.detail(body.getSourceId());
            context.put("sourceType", "PURCHASE_RECEIPT");
            context.put("companyId", receipt.getCompanyId());
            context.put("receiptNo", receipt.getReceiptNo());
            context.put("receiptDate", receipt.getReceiptDate());
            context.put("netAmount", receipt.getLines().stream()
                    .map(PurchaseReceiptVO.Line::getNetAmount).map(AmountUtil::nvl)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            context.put("taxAmount", receipt.getLines().stream()
                    .map(PurchaseReceiptVO.Line::getTaxAmount).map(AmountUtil::nvl)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            context.put("amount", receipt.getLines().stream()
                    .map(PurchaseReceiptVO.Line::getAmount).map(AmountUtil::nvl)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            context.put("lines", receipt.getLines());
            return context;
        }
        if (body.getSourceType() == ErpStatus.VoucherSource.SETTLEMENT) {
            DailySettlement daily = settlementMapper.selectById(body.getSourceId());
            if (daily == null) {
                throw new ServiceException("日结单不存在");
            }
            dataScopeService.requireStore(daily.getStoreId());
            context.put("sourceType", "SETTLEMENT");
            context.put("companyId", daily.getCompanyId());
            context.put("bizDate", daily.getBizDate());
            context.put("grossSales", daily.getGrossSales());
            context.put("returnAmount", daily.getReturnAmount());
            context.put("netSales", daily.getNetSales());
            context.put("taxAmount", daily.getTaxAmount());
            context.put("costAmount", daily.getCostAmount());
            context.put("actualCash", daily.getActualCash());
            context.put("totalDiff", daily.getTotalDiff());
            return context;
        }
        throw new ServiceException("不支持的凭证来源类型");
    }

    public AiReplenishmentSuggestVO replenishmentSuggest(AiReplenishmentSuggestDTO body) {
        long start = System.currentTimeMillis();
        dataScopeService.requireStore(body.getStoreId());
        Store store = requireStore(body.getStoreId());
        Warehouse warehouse = storeWarehouse(store.getId());
        int safetyDays = body.getSafetyDays() == null ? 15 : Math.max(body.getSafetyDays(), 1);
        LocalDate today = LocalDate.now();
        Date startDate = Date.from(today.minusDays(89)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date recentStartDate = Date.from(today.minusDays(29)
                .atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date tomorrow = Date.from(today.plusDays(1)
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
        List<InventoryBalance> balances = inventoryService.listBalance(
                store.getCompanyId(), warehouse.getId(), null);
        Map<Long, List<InventoryBalance>> balancesByProduct = balances.stream()
                .collect(Collectors.groupingBy(InventoryBalance::getProductId));
        Map<Long, BigDecimal> currentQtyByProduct = balances.stream()
                .collect(Collectors.groupingBy(InventoryBalance::getProductId,
                        Collectors.reducing(BigDecimal.ZERO,
                                balance -> AmountUtil.nvl(balance.getQty())
                                        .subtract(AmountUtil.nvl(balance.getLockedQty())),
                                BigDecimal::add)));
        Set<Long> batchIds = balances.stream()
                .map(InventoryBalance::getBatchId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        Map<Long, InventoryBatch> batchesById = batchIds.isEmpty() ? Map.of()
                : batchMapper.selectBatchIds(batchIds).stream()
                .collect(Collectors.toMap(InventoryBatch::getId, Function.identity()));
        InventoryTransferLineMapper.TransferLineQuery inTransitQuery =
                new InventoryTransferLineMapper.TransferLineQuery();
        inTransitQuery.setStoreId(store.getId());
        inTransitQuery.setProductIds(productIds);
        Map<Long, BigDecimal> inTransitByProduct = transferLineMapper.inTransitByProducts(inTransitQuery)
                .stream()
                .collect(Collectors.toMap(InventoryTransferLineMapper.ProductQty::getProductId,
                        item -> AmountUtil.nvl(item.getQty()), BigDecimal::add));
        PosSaleLineMapper.SaleLineQuery netSalesQuery = new PosSaleLineMapper.SaleLineQuery();
        netSalesQuery.setStoreId(store.getId());
        netSalesQuery.setStartDate(startDate);
        netSalesQuery.setEndDate(tomorrow);
        netSalesQuery.setProductIds(productIds);
        Map<Long, BigDecimal> netSalesByProduct = saleLineMapper.netSalesQtyByProducts(netSalesQuery)
                .stream()
                .collect(Collectors.toMap(PosSaleLineMapper.ProductQty::getProductId,
                        item -> AmountUtil.nvl(item.getQty()), BigDecimal::add));
        PosSaleLineMapper.SaleLineQuery recentQuery = new PosSaleLineMapper.SaleLineQuery();
        recentQuery.setStoreId(store.getId());
        recentQuery.setStartDate(recentStartDate);
        recentQuery.setEndDate(tomorrow);
        recentQuery.setProductIds(productIds);
        Map<Long, BigDecimal> recentSalesByProduct = saleLineMapper.netSalesQtyByProducts(recentQuery)
                .stream()
                .collect(Collectors.toMap(PosSaleLineMapper.ProductQty::getProductId,
                        item -> AmountUtil.nvl(item.getQty()), BigDecimal::add));
        List<AiReplenishmentSuggestVO.Item> items = new ArrayList<>();
        for (Long productId : productIds) {
            Product product = products.get(productId);
            if (product == null || !Integer.valueOf(1).equals(product.getStatus())) {
                continue;
            }
            BigDecimal currentQty = currentQtyByProduct.getOrDefault(productId, BigDecimal.ZERO);
            BigDecimal inTransitQty = inTransitByProduct.getOrDefault(productId, BigDecimal.ZERO);
            BigDecimal netSales = netSalesByProduct.getOrDefault(productId, BigDecimal.ZERO);
            BigDecimal avgDailySales = netSales.divide(BigDecimal.valueOf(90), 4, RoundingMode.HALF_UP);
            BigDecimal recentSales = recentSalesByProduct.getOrDefault(productId, BigDecimal.ZERO);
            BigDecimal recentDaily = recentSales.divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP);
            BigDecimal trendFactor = avgDailySales.signum() == 0
                    ? (recentDaily.signum() > 0 ? BigDecimal.valueOf(1.5) : BigDecimal.ONE)
                    : recentDaily.divide(avgDailySales, 4, RoundingMode.HALF_UP)
                    .max(new BigDecimal("0.50")).min(BigDecimal.valueOf(2));
            BigDecimal formulaQty = avgDailySales.multiply(BigDecimal.valueOf(safetyDays))
                    .subtract(currentQty).subtract(inTransitQty)
                    .max(BigDecimal.ZERO).setScale(4, RoundingMode.HALF_UP);
            BigDecimal expiryRisk = BigDecimal.ZERO;
            if (Integer.valueOf(1).equals(product.getBatchManaged())) {
                int warnDays = product.getExpiryWarnDays() == null ? 0 : product.getExpiryWarnDays();
                LocalDate limit = today.plusDays(Math.max(warnDays, 0));
                for (InventoryBalance balance : balancesByProduct.getOrDefault(productId, List.of())) {
                    InventoryBatch batch = batchesById.get(balance.getBatchId());
                    if (batch != null && batch.getExpiryDate() != null
                            && !date(batch.getExpiryDate()).isAfter(limit)) {
                        expiryRisk = expiryRisk.add(AmountUtil.nvl(balance.getQty()));
                    }
                }
            }
            BigDecimal suggested = avgDailySales.multiply(trendFactor)
                    .multiply(BigDecimal.valueOf(safetyDays))
                    .subtract(currentQty.subtract(expiryRisk)).subtract(inTransitQty)
                    .max(BigDecimal.ZERO).setScale(4, RoundingMode.HALF_UP);
            AiReplenishmentSuggestVO.Item item = new AiReplenishmentSuggestVO.Item();
            item.setProductId(productId);
            item.setProductCode(product.getCode());
            item.setProductName(product.getName());
            item.setCurrentQty(currentQty);
            item.setInTransitQty(inTransitQty);
            item.setAvgDailySales(avgDailySales);
            item.setSuggestedQty(suggested);
            item.setFormulaQty(formulaQty);
            item.setExpiryRiskQty(expiryRisk);
            item.setTrendFactor(trendFactor);
            item.setReason("近90天净销量" + netSales.stripTrailingZeros().toPlainString()
                    + "，近30天净销量" + recentSales.stripTrailingZeros().toPlainString()
                    + "，安全库存" + safetyDays + "天，当前库存"
                    + currentQty.stripTrailingZeros().toPlainString() + "，在途"
                    + inTransitQty.stripTrailingZeros().toPlainString()
                    + "，临期库存" + expiryRisk.stripTrailingZeros().toPlainString()
                    + "，趋势系数" + trendFactor.stripTrailingZeros().toPlainString());
            items.add(item);
        }
        AiReplenishmentSuggestVO result = new AiReplenishmentSuggestVO();
        result.setFallback(true);
        result.setItems(items);
        if (aiProperties.isEnable() && !items.isEmpty()) {
            Map<String, Object> request = new HashMap<>();
            request.put("safetyDays", safetyDays);
            request.put("items", items);
            try {
                AiModelResult.Replenishment output = aiGateway.call(
                        userPrompt(DEFAULT_REPLENISHMENT_USER_PROMPT, request),
                        AiModelResult.Replenishment.class);
                if (applyReplenishmentModelResult(items, output.getItems())) {
                    result.setFallback(false);
                    recordModelCall(ErpStatus.AiScene.REPLENISHMENT,
                            ErpStatus.AuditBizType.REPLENISHMENT, null, request, output, start,
                            ErpStatus.AiStatus.SUCCESS, null);
                } else {
                    recordCallLog(ErpStatus.AiScene.REPLENISHMENT,
                            ErpStatus.AuditBizType.REPLENISHMENT, null, request, "模型输出无可匹配商品",
                            start, ErpStatus.AiStatus.FAILED, "AI_003", modelCode, AI_PROMPT_VERSION);
                }
            } catch (Exception e) {
                recordCallLog(ErpStatus.AiScene.REPLENISHMENT,
                        ErpStatus.AuditBizType.REPLENISHMENT, null, request, e.getMessage(),
                        start, ErpStatus.AiStatus.FAILED, "AI_CALL_FAILED", modelCode, AI_PROMPT_VERSION);
            }
        }
        AiSuggestion suggestion = recordSuggestion(ErpStatus.AiScene.REPLENISHMENT,
                ErpStatus.AuditBizType.REPLENISHMENT, store.getId(), result, BigDecimal.valueOf(0.80));
        result.setSuggestionId(suggestion.getId());
        if (result.getFallback()) {
            recordCall(ErpStatus.AiScene.REPLENISHMENT, ErpStatus.AuditBizType.REPLENISHMENT, null,
                    body, "items=" + items.size(), start);
        }
        return result;
    }

    /**
     * 组装场景用户提示词。
     *
     * <p>场景输出格式、业务约束和输入数据只放在用户提示词中；全局系统提示词固定描述模型角色和工作职责。
     */
    private String userPrompt(String instruction, Object input) {
        return instruction + "\n输入数据：\n" + JsonUtil.toJson(input);
    }

    private boolean applyReplenishmentModelResult(List<AiReplenishmentSuggestVO.Item> items,
                                                  List<AiModelResult.ReplenishmentItem> rows) {
        if (rows == null) {
            return false;
        }
        Map<Long, AiReplenishmentSuggestVO.Item> byProduct = items.stream()
                .collect(Collectors.toMap(AiReplenishmentSuggestVO.Item::getProductId, Function.identity()));
        int applied = 0;
        for (AiModelResult.ReplenishmentItem row : rows) {
            if (row == null) {
                continue;
            }
            Long productId = row.getProductId();
            BigDecimal qty = row.getSuggestedQty();
            AiReplenishmentSuggestVO.Item item = productId == null ? null : byProduct.get(productId);
            if (item == null || qty == null || qty.signum() < 0) {
                continue;
            }
            item.setSuggestedQty(qty.setScale(4, RoundingMode.HALF_UP));
            if (StrUtil.isNotBlank(row.getReason())) {
                item.setReason(row.getReason());
            }
            applied++;
        }
        return applied > 0;
    }

    private Long parseLong(Object value) {
        try {
            return value == null ? null : Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate date(Date value) {
        return value.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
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
        Calendar end = Calendar.getInstance();
        end.setTime(daily.getBizDate());
        end.add(Calendar.DAY_OF_MONTH, 1);
        List<PosSale> sales = posSaleMapper.selectList(Wrappers.<PosSale>lambdaQuery()
                .eq(PosSale::getStoreId, daily.getStoreId())
                .ge(PosSale::getBizDate, daily.getBizDate())
                .lt(PosSale::getBizDate, end.getTime())
                .in(PosSale::getStatus, ErpStatus.PosSale.COMPLETED,
                        ErpStatus.PosSale.PARTIALLY_RETURNED, ErpStatus.PosSale.RETURNED)
                .eq(PosSale::getIsDeleted, 0));
        List<PosSale> returns = sales.stream()
                .filter(sale -> Objects.equals(sale.getSaleType(), ErpStatus.PosSaleType.RETURN))
                .toList();
        BigDecimal salesGross = sales.stream()
                .filter(sale -> Objects.equals(sale.getSaleType(), ErpStatus.PosSaleType.SALE))
                .map(PosSale::getGrossAmount).map(AmountUtil::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundAmount = returns.stream()
                .map(PosSale::getGrossAmount).map(AmountUtil::nvl).map(BigDecimal::abs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (returns.size() >= 3 || (salesGross.signum() > 0
                && refundAmount.compareTo(salesGross.multiply(new BigDecimal("0.20"))) > 0)) {
            risks.add(risk("ABNORMAL_REFUND", "HIGH",
                    "退货 " + returns.size() + " 笔，退款金额 " + refundAmount.stripTrailingZeros().toPlainString() + " 元",
                    "逐笔核对原销售单、退货数量和退款渠道"));
        }
        BigDecimal discount = sales.stream().map(PosSale::getDiscountAmount).map(AmountUtil::nvl)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (discount.signum() > 0) {
            risks.add(risk("ABNORMAL_DISCOUNT", "MEDIUM",
                    "存在折扣金额 " + discount.stripTrailingZeros().toPlainString() + " 元",
                    "核对折扣权限和审批记录"));
        }
        long abnormalTime = sales.stream().filter(sale -> {
            if (sale.getCreateTime() == null) {
                return false;
            }
            Calendar hour = Calendar.getInstance();
            hour.setTime(sale.getCreateTime());
            int value = hour.get(Calendar.HOUR_OF_DAY);
            return value < 7 || value >= 23;
        }).count();
        if (abnormalTime >= 3) {
            risks.add(risk("ABNORMAL_TIME", "MEDIUM",
                    "非营业时段存在 " + abnormalTime + " 笔交易",
                    "核对交接班记录和异常时段销售明细"));
        }
        Map<Long, Long> returnsByShift = returns.stream()
                .filter(sale -> sale.getShiftId() != null)
                .collect(Collectors.groupingBy(PosSale::getShiftId, Collectors.counting()));
        Long abnormalShift = returnsByShift.entrySet().stream()
                .filter(entry -> entry.getValue() >= 3)
                .map(Map.Entry::getKey).findFirst().orElse(null);
        if (abnormalShift != null) {
            risks.add(risk("CASHIER_ANOMALY", "HIGH",
                    "班次 " + abnormalShift + " 退货集中，共 " + returnsByShift.get(abnormalShift) + " 笔",
                    "核对收银员操作日志和相关原销售单"));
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
        long pending = suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.PENDING));
        long accepted = suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.ACCEPTED));
        long rejected = suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                .eq(AiSuggestion::getStatus, ErpStatus.AiSuggestionStatus.REJECTED));
        long decided = accepted + rejected;
        long suggestions = pending + accepted + rejected;
        long lowConfidence = suggestionMapper.selectCount(Wrappers.<AiSuggestion>lambdaQuery()
                .lt(AiSuggestion::getConfidence, new BigDecimal("0.75")));
        long calls = callLogMapper.selectCount(Wrappers.<AiCallLog>lambdaQuery());
        long failed = callLogMapper.selectCount(Wrappers.<AiCallLog>lambdaQuery()
                .eq(AiCallLog::getStatus, ErpStatus.AiStatus.FAILED));
        BigDecimal averageLatency = callLogMapper.averageLatency();
        if (averageLatency == null) {
            averageLatency = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        Map<String, Long> rejectReasons = new TreeMap<>();
        for (Map<String, Object> stat : feedbackMapper.rejectReasonStats()) {
            rejectReasons.put(String.valueOf(stat.get("reason")),
                    Long.parseLong(String.valueOf(stat.get("cnt"))));
        }
        return new AiFeedbackStatsVO(
                pending, accepted, rejected,
                ratio(accepted, decided),
                ratio(failed, calls),
                ratio(lowConfidence, suggestions),
                averageLatency,
                rejectReasons);
    }

    private BigDecimal ratio(long value, long total) {
        return total == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(value).divide(BigDecimal.valueOf(total), 4, RoundingMode.HALF_UP);
    }

    public void unavailable() {
        throw new ServiceException(50301, "AI 功能未启用，请手工完成当前操作");
    }

    private void requireAiEnabled() {
        if (!aiProperties.isEnable()) {
            unavailable();
        }
        int limit = configService.integer("AI_DAILY_LIMIT", 1000);
        if (limit > 0) {
            Date start = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
            long todayCalls = callLogMapper.selectCount(Wrappers.<AiCallLog>lambdaQuery()
                    .ge(AiCallLog::getCreateTime, start));
            if (todayCalls >= limit) {
                throw new ServiceException(42901, "AI 今日调用次数已达上限，请手工完成当前操作");
            }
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
        if (reportType < ErpStatus.ReportType.STORE_SALES
                || reportType > ErpStatus.ReportType.STORE_PROFIT) {
            throw new ServiceException(42202, "当前问数维度不在只读查询白名单内");
        }
        dataScopeService.requireCompanyContext(companyId);
        query.setReportType(reportType);
        query.setCompanyId(companyId);
        query.setStoreId(parseLong(output.get("storeId")));
        query.setProductId(parseLong(output.get("productId")));
        if (output.get("category") != null && !String.valueOf(output.get("category")).isBlank()) {
            query.setCategory(String.valueOf(output.get("category")));
        }
        if (query.getStoreId() != null) {
            dataScopeService.requireStore(query.getStoreId());
        }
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
            case ErpStatus.ReportType.STORE_INVENTORY -> reportService.storeInventory(query).stream()
                    .map(row -> row(row.getProductId(), row.getProductName(), row.getQty()))
                    .toList();
            case ErpStatus.ReportType.REPLENISHMENT -> reportService.replenishment(query).stream()
                    .map(row -> row(row.getRequestId(), row.getRequestNo(), row.getExecutionRate()))
                    .toList();
            case ErpStatus.ReportType.DAILY_SETTLEMENT -> reportService.dailySettlement(query).stream()
                    .map(row -> row(row.getStoreId(),
                            row.getStoreName() + " " + DateUtil.format(row.getBizDate(), DateUtil.NORM_DATE_PATTERN),
                            row.getTotalDiff()))
                    .toList();
            case ErpStatus.ReportType.STORE_PROFIT -> reportService.storeProfit(query).stream()
                    .map(row -> row(row.getStoreId(), row.getStoreName(), row.getGrossProfit()))
                    .toList();
            default -> throw new ServiceException(42202, "当前问数维度不在只读查询白名单内");
        };
    }

    private List<Map<String, Object>> compareStoreSales(ReportQuery query, Date compareStart, Date compareEnd,
                                                       BigDecimal threshold) {
        ReportQuery currentQuery = copyReportQuery(query);
        ReportQuery compareQuery = copyReportQuery(query);
        compareQuery.setStartDate(compareStart);
        compareQuery.setEndDate(compareEnd);
        Map<Long, BigDecimal> compareSales = reportService.storeSales(compareQuery).stream()
                .collect(Collectors.toMap(row -> row.getStoreId(),
                        row -> AmountUtil.nvl(row.getNetSales()), (left, right) -> left));
        return reportService.storeSales(currentQuery).stream().map(row -> {
            BigDecimal previous = compareSales.get(row.getStoreId());
            if (previous == null || previous.signum() == 0) {
                return null;
            }
            BigDecimal current = AmountUtil.nvl(row.getNetSales());
            BigDecimal rate = current.subtract(previous)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(previous, 2, RoundingMode.HALF_UP);
            return rate.compareTo(threshold) <= 0 ? row(row.getStoreId(), row.getStoreName(), rate) : null;
        }).filter(Objects::nonNull).toList();
    }

    private ReportQuery copyReportQuery(ReportQuery source) {
        ReportQuery copy = new ReportQuery();
        copy.setReportType(source.getReportType());
        copy.setCompanyId(source.getCompanyId());
        copy.setStoreId(source.getStoreId());
        copy.setProductId(source.getProductId());
        copy.setCategory(source.getCategory());
        copy.setStartDate(source.getStartDate());
        copy.setEndDate(source.getEndDate());
        copy.setAllowedCompanyIds(source.getAllowedCompanyIds());
        copy.setAllowedStoreIds(source.getAllowedStoreIds());
        return copy;
    }

    private Date parseDate(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        try {
            return DateUtil.date(LocalDate.parse(String.valueOf(value)));
        } catch (Exception e) {
            throw new ServiceException(42201, "问数时间范围格式不合法");
        }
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

    private <T> T callModel(int scene, int bizType, Long bizId, Object request,
                            long startMillis, Supplier<T> call) {
        try {
            return call.get();
        } catch (RuntimeException e) {
            String errorCode = e instanceof ServiceException serviceException
                    ? String.valueOf(serviceException.getCode()) : "AI_CALL_FAILED";
            recordCallLog(scene, bizType, bizId, request, e.getMessage(), startMillis,
                    ErpStatus.AiStatus.FAILED, errorCode, modelCode, AI_PROMPT_VERSION);
            throw e;
        }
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

    private void validateVoucherLines(AiVoucherSuggestVO result, Long companyId) {
        if (result.getLines() == null || result.getLines().isEmpty()) {
            throw new ServiceException(42201, "AI 凭证建议格式不合法");
        }
        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        for (AiVoucherSuggestVO.Line line : result.getLines()) {
            if (line.getDirection() == null || line.getAmount() == null || line.getAmount().signum() < 0) {
                throw new ServiceException(42201, "AI 凭证建议格式不合法");
            }
            FinAccount account = finAccountMapper.selectOne(Wrappers.<FinAccount>lambdaQuery()
                    .eq(FinAccount::getCompanyId, companyId)
                    .eq(FinAccount::getCode, line.getAccountCode())
                    .eq(FinAccount::getStatus, 1)
                    .last("LIMIT 1"));
            if (account == null || !Integer.valueOf(1).equals(account.getIsLeaf())) {
                throw new ServiceException(42201, "AI 建议引用了不存在的末级科目");
            }
            line.setAccountName(account.getName());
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
        if (Objects.equals(suggestion.getBizType(), ErpStatus.AuditBizType.PURCHASE_RECEIPT)
                && suggestion.getBizId() != null) {
            purchaseReceiptService.detail(suggestion.getBizId());
        } else if (Objects.equals(suggestion.getBizType(), ErpStatus.AuditBizType.SETTLEMENT)
                && suggestion.getBizId() != null) {
            DailySettlement daily = settlementMapper.selectById(suggestion.getBizId());
            if (daily == null) {
                throw new ServiceException("日结单不存在");
            }
            dataScopeService.requireStore(daily.getStoreId());
        } else if (Objects.equals(suggestion.getBizType(), ErpStatus.AuditBizType.REPLENISHMENT)
                && suggestion.getBizId() != null) {
            dataScopeService.requireStore(suggestion.getBizId());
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
