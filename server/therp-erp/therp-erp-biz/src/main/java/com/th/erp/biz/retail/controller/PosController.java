package com.th.erp.biz.retail.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.cache.annotation.Idempotent;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.retail.dto.PosReturnDTO;
import com.th.erp.api.retail.dto.PosSaleDTO;
import com.th.erp.api.retail.dto.PosShiftCloseDTO;
import com.th.erp.api.retail.dto.PosShiftOpenDTO;
import com.th.erp.api.retail.dto.query.PosProductQuery;
import com.th.erp.api.retail.dto.query.PosSaleQuery;
import com.th.erp.api.retail.dto.query.PosStockQuery;
import com.th.erp.api.retail.vo.PosProductVO;
import com.th.erp.api.retail.vo.PosSalePostVO;
import com.th.erp.api.retail.vo.PosSaleSyncResultVO;
import com.th.erp.api.retail.vo.PosSaleVO;
import com.th.erp.api.retail.vo.PosShiftVO;
import com.th.erp.api.retail.vo.PosStockVO;
import com.th.erp.biz.retail.service.IPosSaleService;
import com.th.erp.biz.retail.service.IPosShiftService;
import com.th.erp.biz.retail.service.PosSaleSyncService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * POS 收银接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/pos")
@Tag(name = "POS 收银", description = "班次、商品、库存、销售和离线同步API接口控制器")
public class PosController {

    private final IPosShiftService shiftService;
    private final IPosSaleService saleService;
    private final PosSaleSyncService saleSyncService;

    @PostMapping("/shifts/open")
    @PreAuthorize("pos:shift:open")
    @Operation(summary = "POS-开班")
    public R<PosShiftVO> openShift(@RequestBody @Valid PosShiftOpenDTO body) {
        return R.data(shiftService.open(body));
    }

    @PostMapping("/shifts/{id}/close")
    @PreAuthorize("pos:shift:close")
    @Operation(summary = "POS-关班")
    public R<PosShiftVO> closeShift(@PathVariable Long id,
                                    @RequestBody @Valid PosShiftCloseDTO body) {
        return R.data(shiftService.close(id, body));
    }

    @PostMapping("/shifts/current")
    @PreAuthorize("pos:shift:open")
    @Operation(summary = "POS-当前开班")
    public R<PosShiftVO> currentShift(@RequestBody Long storeId) {
        return R.data(shiftService.current(storeId));
    }

    @GetMapping("/products")
    @PreAuthorize("pos:product:query")
    @Operation(summary = "POS-商品查询")
    public R<List<PosProductVO>> products(@Valid @ModelAttribute PosProductQuery query) {
        return R.data(saleService.products(query));
    }

    @GetMapping("/stock")
    @PreAuthorize("pos:stock:query")
    @Operation(summary = "POS-门店库存查询")
    public R<List<PosStockVO>> stock(@Valid @ModelAttribute PosStockQuery query) {
        return R.data(saleService.stock(query));
    }

    @PostMapping("/sales")
    @PreAuthorize("pos:sale:create")
    @Idempotent(key = "#body.storeId + ':' + #body.clientSaleId", ttl = 300, message = "该销售单正在处理或已提交")
    @Operation(summary = "POS-提交销售")
    public R<PosSalePostVO> createSale(@RequestBody @Valid PosSaleDTO body) {
        return R.data(saleService.createSale(body, false));
    }

    @PostMapping("/sales/return")
    @PreAuthorize("pos:sale:return")
    @Idempotent(key = "#body.storeId + ':' + #body.clientSaleId", ttl = 300, message = "该退货单正在处理或已提交")
    @Operation(summary = "POS-退货")
    public R<PosSalePostVO> createReturn(@RequestBody @Valid PosReturnDTO body) {
        return R.data(saleService.createReturn(body, false));
    }

    @PostMapping("/sales/sync")
    @PreAuthorize("pos:sale:sync")
    @Idempotent(header = "Idempotency-Key", ttl = 300, message = "该离线同步批次正在处理或已提交")
    @Operation(summary = "POS-离线销售批量同步")
    public R<PosSaleSyncResultVO> sync(@RequestBody @Valid List<PosSaleDTO> body) {
        return R.data(saleSyncService.sync(body));
    }

    @GetMapping("/sales")
    @PreAuthorize("pos:sale:pageList")
    @Operation(summary = "POS-销售查询")
    public R<IPage<PosSaleVO>> sales(@ModelAttribute PosSaleQuery query) {
        return R.data(saleService.pageList(query));
    }

    @GetMapping("/sales/{id}")
    @PreAuthorize("pos:sale:detail")
    @Operation(summary = "POS-销售详情")
    public R<PosSaleVO> saleDetail(@PathVariable Long id) {
        return R.data(saleService.detail(id));
    }

    @PostMapping("/sales/{id}/conflict/resolve")
    @PreAuthorize("pos:sale:resolve")
    @Operation(summary = "POS-处理离线销售同步冲突")
    public R<String> resolveConflict(@PathVariable Long id) {
        saleService.resolveConflict(id);
        return R.success("冲突已处理，可使用原客户端销售标识重新同步");
    }

    @PostMapping("/sales/{id}/print")
    @PreAuthorize("pos:sale:create")
    @Operation(summary = "POS-记录小票打印或重打")
    public R<String> recordPrint(@PathVariable Long id) {
        saleService.recordPrint(id);
        return R.success("已记录打印");
    }
}
