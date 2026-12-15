package com.th.erp.api.platform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import com.th.erp.api.common.typehandler.JsonbTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 关键业务操作审计日志
 */
@Data
@TableName("ep_audit_log")
@EqualsAndHashCode(callSuper = true)
public class AuditLog extends BaseEntity implements Serializable {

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
     * 所属门店id
     */
    private Long storeId;

    /**
     * 操作用户id
     */
    private Long userId;

    /**
     * 业务类型 1=公司 2=门店 3=商品 4=供应商 5=仓库 6=门店商品 7=采购订单 8=采购收货 9=补货 10=调拨 11=门店收货 12=POS班次 13=POS销售 14=日结 15=凭证 16=认证 17=调价 18=报表问数 19=库存调整 20=会计期间 21=会计科目 22=记账规则
     */
    private Integer bizType;

    /**
     * 业务单据ID
     */
    private Long bizId;

    /**
     * 审计动作 1=创建 2=修改 3=删除 4=提交 5=审批 6=过账 7=取消 8=红冲 9=确认 10=登录 11=登出 12=登录失败 13=驳回 14=打印 15=开启 16=关闭
     */
    private Integer action;

    /**
     * 变更前业务数据 JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String beforeJson;

    /**
     * 变更后业务数据或事件详情 JSON
     */
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String afterJson;

    /**
     * 客户端IP地址
     */
    private String ip;

    /**
     * 客户端User-Agent
     */
    private String userAgent;

    /**
     * HTTP 请求链路id
     */
    private String requestId;

    /**
     * 分布式链路ID
     */
    private String traceId;
}
