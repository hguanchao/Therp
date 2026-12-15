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
 * 报表同步和异步导出任务
 */
@Data
@TableName("rpt_export_task")
@EqualsAndHashCode(callSuper = true)
public class RptExportTask extends BaseEntity implements Serializable {

    /**
     * 主键id
     */
    @TableId
    private Long id;

    /**
     * 所属公司id
     */
    private Long companyId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 报表类型 1=门店销售 2=商品销售 3=门店库存 4=补货执行 5=日结汇总 6=门店毛利
     */
    private Integer reportType;

    /**
     * 报表查询参数和数据范围 JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String queryParams;

    /**
     * 任务状态 0=待执行 1=执行中 2=成功 3=失败
     */
    private Integer status;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 导出文件存储路径
     */
    private String filePath;

    /**
     * 导出行数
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
     * 完成时间
     */
    private Date finishedAt;
}
