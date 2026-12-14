package com.th.erp.biz.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.masterdata.dto.CompanyDTO;
import com.th.erp.api.masterdata.dto.query.CompanyQuery;
import com.th.erp.api.masterdata.entity.Company;
import com.th.erp.api.masterdata.vo.CompanyVO;

import java.util.List;

/**
 * 公司管理服务
 */
public interface ICompanyService extends IService<Company> {

    /**
     * 公司分页列表
     *
     * @param body 查询条件
     * @return 分页列表
     */
    IPage<CompanyVO> pageList(CompanyQuery body);

    /**
     * 保存公司
     *
     * @param body 表单数据
     * @return 是否成功
     */
    boolean save(CompanyDTO body);

    /**
     * 删除公司
     *
     * @param ids 数据id，支持批量
     * @return 是否成功
     */
    boolean deleted(List<Long> ids);
}
