package com.th.common.jdbc.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;

class MpServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> {
}
