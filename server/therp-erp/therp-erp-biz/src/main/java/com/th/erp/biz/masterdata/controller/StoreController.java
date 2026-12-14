package com.th.erp.biz.masterdata.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.http.R;
import com.th.common.core.utils.ObjUtil;
import com.th.common.security.annotation.PreAuthorize;
import com.th.erp.api.masterdata.dto.StoreDTO;
import com.th.erp.api.masterdata.dto.query.StoreQuery;
import com.th.erp.api.masterdata.vo.StoreVO;
import com.th.erp.biz.masterdata.service.IStoreService;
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
 * 门店管理接口
 */
@RestController
@AllArgsConstructor
@RequestMapping("/stores")
@Tag(name = "门店管理", description = "门店管理API接口控制器")
public class StoreController {

    private final IStoreService service;

    @PostMapping("/pageList")
    @PreAuthorize("masterdata:store:pageList")
    @Operation(summary = "门店管理-分页列表", description = "传入查询条件")
    public R<IPage<StoreVO>> pageList(@RequestBody StoreQuery body) {
        return R.data(service.pageList(body));
    }

    @PostMapping("/save")
    @PreAuthorize("masterdata:store:save")
    @Operation(summary = "门店管理-编辑信息", description = "传入表单数据")
    public R<String> save(@RequestBody @Valid StoreDTO body) {
        boolean isSuccess = service.save(body);
        String msg = ObjUtil.isEmpty(body.getId()) ? "新增" : "修改";
        return isSuccess ? R.success(msg + "成功") : R.fail(msg + "失败");
    }

    @PostMapping("/deleted")
    @PreAuthorize("masterdata:store:deleted")
    @Operation(summary = "门店管理-删除信息", description = "传入门店id(支持批量)")
    public R<String> deleted(@RequestBody List<Long> ids) {
        boolean isSuccess = service.deleted(ids);
        return isSuccess ? R.success("删除成功") : R.fail("删除失败");
    }
}
