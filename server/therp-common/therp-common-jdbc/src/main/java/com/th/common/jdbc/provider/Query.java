package com.th.common.jdbc.provider;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@Tag(name = "查询条件")
@Schema(description = "查询条件")
public class Query implements Serializable {

    /**
     * 当前页
     */
    @Schema(description = "当前页", defaultValue = "1")
    private Integer current = 1;

    /**
     * 每页的数量
     */
    @Schema(description = "每页的数量", defaultValue = "10")
    private Integer size = 10;

    /**
     * 排序的字段
     */
    @Schema(description = "排序的字段")
    List<OrderItem> orders;

    @JsonIgnore
    @Schema(description = "可见公司id")
    private Set<Long> allowedCompanyIds;

    @JsonIgnore
    @Schema(description = "可见门店id")
    private Set<Long> allowedStoreIds;

    @JsonIgnore
    @Schema(description = "仅本人数据时当前用户id")
    private Long selfUserId;

    public void addAllowedCompanyId(Long companyId) {
        if (companyId == null) {
            return;
        }
        if (allowedCompanyIds == null) {
            allowedCompanyIds = new HashSet<>();
        }
        allowedCompanyIds.add(companyId);
    }

    public void addAllowedStoreId(Long storeId) {
        if (storeId == null) {
            return;
        }
        if (allowedStoreIds == null) {
            allowedStoreIds = new HashSet<>();
        }
        allowedStoreIds.add(storeId);
    }
}
