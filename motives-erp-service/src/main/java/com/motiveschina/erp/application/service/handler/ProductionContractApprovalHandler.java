package com.motiveschina.erp.application.service.handler;

import com.motiveschina.erp.application.service.manager.ApprovalHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.production.contract.ProductionContract;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionContractApprovalHandler implements ApprovalHandler {

    public final static String PRODUCTION_CONTRACT = "加工合同";

    @Override
    public Optional<DingApproval> startReview(AbstractDomainRoot domain, DingUser user) {
        if (domain instanceof ProductionContract contract) {

        }
        return Optional.empty();
    }

    @Override
    public void approvalResult(DingApproval approval) {
        if (PRODUCTION_CONTRACT.equals(approval.getBasicInfo().getName())) {
            log.info("加工合同审批结果处理, approvalId: {}", approval.getId());
        }
    }

}

