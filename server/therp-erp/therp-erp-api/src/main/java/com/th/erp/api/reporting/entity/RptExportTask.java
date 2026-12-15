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

    /**
     * 数据id
     */
    @TableId
    private Long id;

    /**
     * 公司id
     */
    private Long companyId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 报表类型
     */
    private Integer reportType;

    /**
     * 查询参数
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String queryParams;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 数据行数
     */
    private Integer rowCount;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 开始时间
     */
    private Date startedAt;

    /**
     * 结束时间
     */
    private Date finishedAt;
}
