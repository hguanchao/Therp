package com.th.common.jdbc.provider;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.core.utils.CollUtil;
import lombok.Data;

import java.io.Serializable;

@Data
public class Page implements Serializable {

    /**
     * 转化成mybatis plus中的Page
     *
     * @param query 查询条件
     * @return IPage
     */
    public static <T> IPage<T> create(Query query) {
        MpPage<T> page = new MpPage<>(query.getCurrent(), query.getSize());
        if (CollUtil.isNotEmpty(query.getOrders())){
            page.addOrder(query.getOrders());
        }
        return page;
    }

    public static <T> IPage<T> of(long current, long size) {
        return new MpPage<>(current, size);
    }
}
