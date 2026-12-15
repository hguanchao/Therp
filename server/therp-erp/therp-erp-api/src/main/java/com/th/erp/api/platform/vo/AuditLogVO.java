package com.th.erp.api.platform.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.th.common.core.utils.DateUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 审计日志展示对象
 */
@Data
@Schema(description = "关键业务操作审计日志")
public class AuditLogVO implements Serializable {

    @Schema(description = "主键id")
    private Long id;

    @Schema(description = "所属公司id")
    private Long companyId;

    @Schema(description = "所属门店id")
    private Long storeId;

    @Schema(description = "操作用户id")
    private Long userId;

    @Schema(description = "业务类型 1=公司 2=门店 3=商品 4=供应商 5=仓库 6=门店商品 7=采购订单 8=采购收货 9=补货 10=调拨 11=门店收货 12=POS班次 13=POS销售 14=日结 15=凭证 16=认证 17=调价 18=报表问数 19=库存调整 20=会计期间 21=会计科目 22=记账规则")
    private Integer bizType;

    @Schema(description = "业务单据ID")
    private Long bizId;

    @Schema(description = "审计动作 1=创建 2=修改 3=删除 4=提交 5=审批 6=过账 7=取消 8=红冲 9=确认 10=登录 11=登出 12=登录失败 13=驳回 14=打印 15=开启 16=关闭")
    private Integer action;

    @Schema(description = "变更前业务数据 JSON")
    private String beforeJson;

    @Schema(description = "变更后业务数据或事件详情 JSON")
    private String afterJson;

    @Schema(description = "客户端IP地址")
    private String ip;

    @Schema(description = "客户端User-Agent")
    private String userAgent;

    @Schema(description = "HTTP 请求链路id")
    private String requestId;

    @Schema(description = "分布式链路ID")
    private String traceId;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = DateUtil.NORM_DATETIME_PATTERN)
    private Date createTime;
}
