package com.th.erp.biz.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.th.erp.api.ai.entity.AiFeedback;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface AiFeedbackMapper extends BaseMapper<AiFeedback> {

    List<Map<String, Object>> rejectReasonStats();
}
