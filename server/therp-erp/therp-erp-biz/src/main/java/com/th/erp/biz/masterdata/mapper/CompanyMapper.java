package com.th.erp.biz.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.masterdata.entity.Company;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公司数据访问
 */
@Mapper
public interface CompanyMapper extends BaseMapper<Company> {
}
