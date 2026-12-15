package com.th.erp.api.masterdata.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.th.common.jdbc.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 门店档案
 */
@Data
@TableName("ep_store")
@EqualsAndHashCode(callSuper = true)
public class Store extends BaseEntity implements Serializable {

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
     * 所属区域id
     */
    private Long regionId;

    /**
     * 门店编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;

    /**
     * 价格组编码
     */
    private String priceGroup;

    /**
     * 状态 0=停用 1=启用
     */
    private Integer status;

    /**
     * 地址
     */
    private String address;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 备注
     */
    private String remark;
}
