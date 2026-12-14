package com.th.erp.biz.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.masterdata.dto.WarehouseDTO;
import com.th.erp.api.masterdata.dto.query.WarehouseQuery;
import com.th.erp.api.masterdata.vo.WarehouseVO;
import com.th.erp.biz.masterdata.service.IWarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 仓库管理接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/warehouses")
@Tag(name = "仓库管理", description = "仓库管理API接口控制器")
public class WarehouseController {

    private final IWarehouseService service;

    @PostMapping("/pageList")
    @PreAuthorize("masterdata:warehouse:pageList")
    @Operation(summary = "仓库管理-分页列表", description = "传入查询条件")
    public R<IPage<WarehouseVO>> pageList(@RequestBody WarehouseQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/save")
    @PreAuthorize("masterdata:warehouse:save")
    @Operation(summary = "仓库管理-编辑信息", description = "传入表单数据")
    public R<String> save(@RequestBody @Valid WarehouseDTO body) {
        boolean isSuccess = service.save(body);
        String msg = ObjUtil.isEmpty(body.getId()) ? "新增" : "修改";
        return isSuccess ? R.success(msg + "成功") : R.fail(msg + "失败");
    }

    @PostMapping("/deleted")
    @PreAuthorize("masterdata:warehouse:deleted")
    @Operation(summary = "仓库管理-删除信息", description = "传入仓库id(支持批量)")
    public R<String> deleted(@RequestBody List<Long> ids) {
        boolean isSuccess = service.deleted(ids);
        return isSuccess ? R.success("删除成功") : R.fail("删除失败");
    }
}
