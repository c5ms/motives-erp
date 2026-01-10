package com.motiveschina.erp.application.service.handler;

import com.motiveschina.erp.application.service.PurchaseContractService;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.manager.PurchaseContractManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalConstant;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContractStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseContractApprovalHandler implements ApprovalHandler {

    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractManager purchaseContractManager;
    private final SettlementManager settlementManager;
    private final MaterialPlanManager materialPlanManager;
    private final MaterialScheduleRepository materialScheduleRepository;

    @Override
    public boolean support(String approvalName) {
        return DingApprovalConstant.PURCHASE_CONTRACT.equals(approvalName);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvalResult(DingApproval approval) {
        try {
            String contractNo = approval.getBasicInfo().getContractNo();
            PurchaseContract contract = purchaseContractRepository.findByNo(contractNo);
            if (contract == null) {
                log.info("采购合同审批结果处理失败，未找到合同, contractNo: {}, approvalId: {}", contractNo, approval.getId());
                return;
            }
            if (PurchaseContractStatus.REVIEW == contract.getStatus()) {
                if (DingApprovalStatus.COMPLETED == approval.getStatus()) {
                    if (approval.getResult() == DingApprovalResult.agree) {
                        //合同提交生效
                        contract = purchaseContractManager.submit(contract.getId());
                        //物料计划
                        var schedules = materialScheduleRepository.findByContractId(contract.getId());
                        PurchaseContract finalContract = contract;
                        schedules.forEach(schedule -> materialPlanManager.signupContractForSchedule(schedule, finalContract));
                        //生成结算单
                        settlementManager.generatePurchaseSettlement(contract);
                    } else if (approval.getResult() == DingApprovalResult.refuse) {
                        contract.refuse();
                    }
                } else if (DingApprovalStatus.TERMINATED == approval.getStatus()) {
                    contract.refuse();
                }
                purchaseContractRepository.save(contract);
            }
        } catch (Exception e) {
            //todo 钉钉机器人通知错误
            log.error("采购合同审批结果处理失败, approvalId: {}", approval.getId(), e);
        }
    }

}

