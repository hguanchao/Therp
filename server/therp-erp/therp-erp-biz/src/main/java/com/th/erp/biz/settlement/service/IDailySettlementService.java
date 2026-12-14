package com.th.erp.biz.settlement.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.th.common.jdbc.base.IService;
import com.th.erp.api.settlement.dto.SettlementCreateDTO;
import com.th.erp.api.settlement.dto.SettlementDiffApproveDTO;
import com.th.erp.api.settlement.dto.SettlementReconcileDTO;
import com.th.erp.api.settlement.dto.SettlementReopenDTO;
import com.th.erp.api.settlement.dto.query.SettlementQuery;
import com.th.erp.api.settlement.entity.DailySettlement;
import com.th.erp.api.settlement.vo.DailySettlementVO;
import com.th.erp.api.settlement.vo.PaymentStatementImportVO;
import com.th.erp.api.settlement.vo.PaymentStatementVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 日结对账服务
 */
public interface IDailySettlementService extends IService<DailySettlement> {

    DailySettlementVO createOrGet(SettlementCreateDTO body);

    DailySettlementVO reconcile(Long id, SettlementReconcileDTO body);

    DailySettlementVO approveDiff(Long id, SettlementDiffApproveDTO body);

    DailySettlementVO confirm(Long id);

    DailySettlementVO reopen(Long id, SettlementReopenDTO body);

    IPage<DailySettlementVO> pageList(SettlementQuery query);

    DailySettlementVO detail(Long id);

    PaymentStatementImportVO importStatements(Long id, MultipartFile file);

    List<PaymentStatementVO> listStatements(Long id);
}
