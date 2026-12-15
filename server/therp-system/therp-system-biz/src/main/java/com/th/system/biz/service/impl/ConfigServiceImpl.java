package com.th.system.biz.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.th.common.core.constant.IntConst;
import com.th.common.core.exception.ServiceException;
import com.th.common.core.utils.BeanUtil;
import com.th.common.core.utils.CollUtil;
import com.th.common.core.utils.ObjUtil;
import com.th.common.jdbc.base.ServiceImpl;
import com.th.common.jdbc.provider.Page;
import com.th.system.api.dto.ConfigDTO;
import com.th.system.api.dto.query.ConfigQuery;
import com.th.system.api.entity.Config;
import com.th.system.api.feign.ISystemFeign;
import com.th.system.api.vo.ConfigVO;
import com.th.system.biz.mapper.ConfigMapper;
import com.th.system.biz.service.IConfigService;
import com.th.system.biz.wrapper.ConfigWrapper;
import com.th.common.security.utils.AuthUtil;
import com.th.erp.api.common.constant.ErpStatus;
import com.th.erp.api.platform.dto.AuditEventDTO;
import com.th.erp.api.platform.feign.IAuditFeign;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.CacheEvict;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConfigServiceImpl extends ServiceImpl<ConfigMapper, Config> implements IConfigService {

    private final IAuditFeign auditFeign;

    @Override
    public IPage<ConfigVO> pageList(ConfigQuery body) {
        ConfigWrapper wrapper = ConfigWrapper.build();
        IPage<Config> pages = page(Page.create(body), wrapper.lambda(body));
        return wrapper.pageVo(pages);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = ISystemFeign.CONFIG_CACHE, allEntries = true)
    public boolean save(ConfigDTO body) {
        Config config = BeanUtil.copy(body, Config.class);
        // 校验配置键名唯一，重复会导致按键取值不确定
        long count = count(Wrappers.<Config>lambdaQuery()
                .eq(Config::getCode, config.getCode())
                .ne(ObjUtil.isNotEmpty(config.getId()), Config::getId, config.getId()));
        if (count > IntConst.ZERO) {
            throw new ServiceException("配置键名[" + config.getCode() + "]已存在");
        }
        boolean success = saveOrUpdate(config);
        if (success) {
            audit(ObjUtil.isNotEmpty(body.getId()) ? ErpStatus.AuditAction.UPDATE : ErpStatus.AuditAction.CREATE,
                    config.getId(), config.getCode() + "=" + config.getValue());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(cacheNames = ISystemFeign.CONFIG_CACHE, allEntries = true)
    public boolean deleted(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            throw new ServiceException("请选择要删除的配置");
        }
        boolean success = removeByIds(ids);
        if (success) {
            audit(ErpStatus.AuditAction.DELETE, ids.size() > 0 ? ids.get(0) : null, "删除参数：" + ids);
        }
        return success;
    }

    private void audit(int action, Long bizId, String detail) {
        try {
            AuditEventDTO event = new AuditEventDTO();
            event.setUserId(AuthUtil.getUserId());
            event.setBizType(ErpStatus.AuditBizType.AUTH);
            event.setBizId(bizId);
            event.setAction(action);
            event.setDetail(detail);
            auditFeign.record(event);
        } catch (Exception ignored) {
            // 审计失败不影响参数维护
        }
    }
}
