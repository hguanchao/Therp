package com.th.erp.biz.platform.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.th.erp.biz.platform.mapper.SequenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * ERP 单据号生成
 */
@Service
@RequiredArgsConstructor
public class SequenceService {

    private final SequenceMapper sequenceMapper;

    public String nextNo(Long companyId, Integer seqType, String prefix, String period) {
        return nextNo(companyId, seqType, prefix, period, 4);
    }

    public String nextNo(Long companyId, Integer seqType, String prefix, String period, int width) {
        Long value = nextValue(companyId, seqType, period);
        return prefix + period + String.format("%0" + width + "d", value);
    }

    public String nextNo(Long companyId, Integer seqType, String prefix, String period,
                         String separator, int width) {
        Long value = nextValue(companyId, seqType, period);
        return prefix + period + separator + String.format("%0" + width + "d", value);
    }

    private Long nextValue(Long companyId, Integer seqType, String period) {
        SequenceMapper.SequenceQuery query = new SequenceMapper.SequenceQuery();
        query.setId(IdWorker.getId());
        query.setCompanyId(companyId);
        query.setSeqType(seqType);
        query.setPeriod(period);
        query.setBatchSize(1);
        return sequenceMapper.nextValue(query);
    }
}
