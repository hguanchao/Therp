package com.th.common.jdbc.provider;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

class MpPage<T> extends Page<T> {

    MpPage(long current, long size) {
        super(current, size);
    }
}
