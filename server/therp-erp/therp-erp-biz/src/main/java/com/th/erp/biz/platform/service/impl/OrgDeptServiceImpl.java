package com.th.erp.biz.platform.service.impl;

import com.th.erp.api.platform.vo.OrgDeptVO;
import com.th.erp.biz.platform.mapper.OrgDeptMapper;
import com.th.erp.biz.platform.service.IOrgDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrgDeptServiceImpl implements IOrgDeptService {

    private final OrgDeptMapper mapper;

    @Override
    public List<OrgDeptVO> listByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return mapper.selectByIds(ids);
    }

    @Override
    public OrgDeptVO getById(Long id) {
        return id == null ? null : mapper.selectById(id);
    }

    @Override
    public List<OrgDeptVO> listAll() {
        return mapper.selectAll();
    }
}
