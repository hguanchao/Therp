package com.th.erp.biz.platform.mapper;

import com.th.erp.api.platform.vo.OrgDeptVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface OrgDeptMapper {

    List<OrgDeptVO> selectByIds(@Param("ids") Collection<Long> ids);

    List<OrgDeptVO> selectAll();

    OrgDeptVO selectById(@Param("id") Long id);
}
