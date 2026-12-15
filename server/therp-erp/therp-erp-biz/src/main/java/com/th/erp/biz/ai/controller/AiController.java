package com.th.erp.biz.ai.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.ai.dto.AiFeedbackDTO;
import com.th.erp.api.ai.dto.AiReceiptExtractDTO;
import com.th.erp.api.ai.dto.AiReplenishmentSuggestDTO;
import com.th.erp.api.ai.dto.AiReportQueryDTO;
import com.th.erp.api.ai.dto.AiSuggestionRejectDTO;
import com.th.erp.api.ai.dto.AiVoucherSuggestDTO;
import com.th.erp.api.ai.dto.query.AiCallLogQuery;
import com.th.erp.api.ai.entity.AiCallLog;
import com.th.erp.api.ai.vo.AiReplenishmentSuggestVO;
import com.th.erp.api.ai.vo.AiReceiptExtractVO;
import com.th.erp.api.ai.vo.AiReportQueryVO;
import com.th.erp.api.ai.vo.AiSettlementAnomalyVO;
import com.th.erp.api.ai.vo.AiSuggestionVO;
import com.th.erp.api.ai.vo.AiVoucherSuggestVO;
import com.th.erp.api.ai.vo.AiFeedbackStatsVO;
import com.th.erp.biz.ai.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 辅助接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/ai")
@Tag(name = "AI 辅助", description = "AI 识别、建议、异常检测、问数和调用审计API接口控制器")
public class AiController {

    private final AiService service;

    @PostMapping("/receipts/extract")
    @PreAuthorize("ai:receipt:extract")
    @Operation(summary = "AI-采购收货单识别")
    public R<AiReceiptExtractVO> extractReceipt(@RequestBody @Valid AiReceiptExtractDTO body) {
        return R.data(service.extractReceipt(body));
    }

    @PostMapping(value = "/receipts/extract/file", consumes = "multipart/form-data")
    @PreAuthorize("ai:receipt:extract")
    @Operation(summary = "AI-采购收货单识别（上传文件）")
    public R<AiReceiptExtractVO> extractReceiptFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("purchaseOrderId") Long purchaseOrderId) {
        return R.data(service.extractReceipt(file, purchaseOrderId));
    }

    @PostMapping("/replenishments/suggest")
    @PreAuthorize("ai:replenishment:suggest")
    @Operation(summary = "AI-补货建议")
    public R<AiReplenishmentSuggestVO> replenishmentSuggest(
            @RequestBody @Valid AiReplenishmentSuggestDTO body) {
        return R.data(service.replenishmentSuggest(body));
    }

    @PostMapping("/settlements/{id}/anomalies")
    @PreAuthorize("ai:settlement:detect")
    @Operation(summary = "AI-日结异常检测")
    public R<AiSettlementAnomalyVO> settlementAnomalies(@PathVariable Long id) {
        return R.data(service.settlementAnomalies(id));
    }

    @PostMapping("/reports/query")
    @PreAuthorize("ai:report:query")
    @Operation(summary = "AI-报表问数")
    public R<AiReportQueryVO> reportQuery(@RequestBody @Valid AiReportQueryDTO body) {
        return R.data(service.reportQuery(body));
    }

    @PostMapping("/vouchers/suggest")
    @PreAuthorize("ai:voucher:suggest")
    @Operation(summary = "AI-凭证科目建议")
    public R<AiVoucherSuggestVO> voucherSuggest(@RequestBody @Valid AiVoucherSuggestDTO body) {
        return R.data(service.voucherSuggest(body));
    }

    @PostMapping("/suggestions/{id}/accept")
    @PreAuthorize("ai:suggestion:accept")
    @Operation(summary = "AI-采纳建议")
    public R<AiSuggestionVO> accept(@PathVariable Long id) {
        return R.data(service.accept(id));
    }

    @PostMapping("/suggestions/{id}/reject")
    @PreAuthorize("ai:suggestion:reject")
    @Operation(summary = "AI-拒绝建议")
    public R<AiSuggestionVO> reject(@PathVariable Long id,
                                    @RequestBody @Valid AiSuggestionRejectDTO body) {
        return R.data(service.reject(id, body.getReason()));
    }

    @PostMapping("/feedback")
    @PreAuthorize("ai:feedback:submit")
    @Operation(summary = "AI-提交建议反馈")
    public R<String> feedback(@RequestBody @Valid AiFeedbackDTO body) {
        service.feedback(body);
        return R.success("反馈成功");
    }

    @GetMapping("/call-logs")
    @PreAuthorize("ai:call-log:pageList")
    @Operation(summary = "AI-调用日志")
    public R<IPage<AiCallLog>> callLogs(@ModelAttribute AiCallLogQuery query) {
        return R.data(service.callLogs(query));
    }

    @GetMapping("/feedback/stats")
    @PreAuthorize("ai:call-log:pageList")
    @Operation(summary = "AI-反馈统计")
    public R<AiFeedbackStatsVO> feedbackStats() {
        return R.data(service.feedbackStats());
    }
}
