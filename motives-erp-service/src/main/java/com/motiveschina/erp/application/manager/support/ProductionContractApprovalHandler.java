package com.motiveschina.erp.application.manager.support;

import com.motiveschina.erp.application.manager.ApprovalHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.production.schedule.ProductionContract;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * 加工合同审批处理器
 *
 * TODO: 功能待实现
 * - startReview: 发起加工合同审批流程
 * - onApprovalResult: 处理审批结果回调
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionContractApprovalHandler
    implements ApprovalHandler<ProductionContract> {

    public static final String BUSINESS_TYPE = "加工合同";

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof ProductionContract;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return BUSINESS_TYPE.equals(approval.getBasicInfo().getName());
    }

    @Override
    public Optional<DingApproval> startReview(ProductionContract contract, DingUser user) {
        // TODO: 实现加工合同审批发起逻辑
        log.warn("加工合同审批功能未实现，contractId: {}", contract.getId());
        return Optional.empty();
    }

    @Override
    public void handleResult(DingApproval approval) {
        // TODO: 实现加工合同审批结果处理逻辑
        log.warn("加工合同审批结果处理功能未实现，approvalId: {}", approval.getId());
    }
}
