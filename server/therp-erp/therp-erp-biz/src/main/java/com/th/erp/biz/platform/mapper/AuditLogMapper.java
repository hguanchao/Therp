package com.th.erp.biz.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.platform.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * ERP 审计日志数据访问
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}
