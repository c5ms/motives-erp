package com.motiveschina.erp.application.service.handler;

import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductionContractApprovalHandler implements ApprovalHandler {

    @Override
    public boolean support(String approvalName) {
        return DingApprovalConstant.PRODUCTION_CONTRACT.equals(approvalName);
    }

    @Override
    public void approvalResult(DingApproval approval) {
        log.info("加工合同审批结果处理, approvalId: {}", approval.getId());
    }

}

