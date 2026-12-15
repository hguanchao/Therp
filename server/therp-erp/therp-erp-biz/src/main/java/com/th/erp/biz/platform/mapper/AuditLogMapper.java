package com.th.erp.biz.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.erp.api.platform.entity.AuditLog;
import com.th.erp.api.platform.dto.query.AuditLogQuery;
import com.th.erp.api.platform.vo.AuditLogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * ERP 审计日志数据访问
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {

    IPage<AuditLogVO> selectPageList(IPage<AuditLogVO> page, @Param("query") AuditLogQuery query);
}
