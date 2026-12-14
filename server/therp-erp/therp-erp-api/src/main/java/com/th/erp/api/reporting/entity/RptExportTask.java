package com.th.erp.api.reporting.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 报表导出任务
 */
@Data
@TableName("rpt_export_task")
@EqualsAndHashCode(callSuper = true)
public class RptExportTask extends BaseEntity implements Serializable {

    @TableId
    private Long id;

    private Long companyId;

    private Long userId;

    private Integer reportType;

    @TableField(typeHandler = JsonbTypeHandler.class)
    private String queryParams;

    private Integer status;

    private String fileName;

    private String filePath;

    private Integer rowCount;

    private String errorMsg;

    private Date startedAt;

    private Date finishedAt;
}
