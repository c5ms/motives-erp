package com.motiveschina.erp.application.service.handler;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.motiveschina.erp.application.config.DingProperties;
import com.motiveschina.erp.application.service.manager.MaterialPlanManager;
import com.motiveschina.erp.application.service.manager.PurchaseContractManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.common.user.DingUser;
import com.motiveschina.erp.domain.plan.material.MaterialScheduleRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContract;
import com.motiveschina.erp.domain.purchase.PurchaseContractRepository;
import com.motiveschina.erp.domain.purchase.PurchaseContractStatus;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Optional;


@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseContractApprovalHandler implements ApprovalHandler {

    private final PurchaseContractRepository purchaseContractRepository;
    private final PurchaseContractManager purchaseContractManager;
    private final SettlementManager settlementManager;
    private final MaterialPlanManager materialPlanManager;
    private final MaterialScheduleRepository materialScheduleRepository;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    public final static String PURCHASE_CONTRACT = "采购合同";


    //    @Override
//    public Optional<DingApproval> startReview(AbstractDomainRoot domain) {
//        var dingApproval = new DingApproval();
//        dingApproval.setProcessCode(processCode);
//        dingApproval.setTitle(title);
//        dingApproval.setOriginatorUserId(user.getUserId());
//        dingApproval.setStatus(DingApprovalStatus.RUNNING);
//        dingApproval.getBasicInfo().setContractNo(contract.getNo().toString());
//        dingApproval.getBasicInfo().setName(PRODUCTION_CONTRACT);
//
//        dingApproval.getAttributes().put("biz", domain.bizType() )
//    }
    @Override
    public Optional<DingApproval> startReview(AbstractDomainRoot domain, DingUser user) {
        if (domain instanceof PurchaseContract contract) {
            var formComponentValues = new ArrayList<OapiProcessinstanceCreateRequest.FormComponentValueVo>();
            var processCode = dingProperties.getCode().getPurchase();
            String title ="客户"+ contract.getCustomer().getShortName() +
                "&" +
                contract.getSupplier().getShortName() +
                "的采购合同";
            formComponentValues.add(DingClient.buildTextComponent(title, "标题"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getAmount() != null && contract.getAmount().getTotalAmountWithTax() != null
                ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));
            var detailText = buildPurchaseDetailText(contract);
            formComponentValues.add(DingClient.buildTextComponent(detailText, "采购明细"));

            var dingApproval = new DingApproval();
            dingApproval.setProcessCode(processCode);
            dingApproval.setTitle(title);
            dingApproval.setOriginatorUserId(user.getUserId());
            dingApproval.setStatus(DingApprovalStatus.RUNNING);
            dingApproval.getBasicInfo().setId(contract.getId());
            dingApproval.getBasicInfo().setContractNo(contract.getNo().toString());
            dingApproval.getBasicInfo().setName(PURCHASE_CONTRACT);
            //发起钉钉审批
            String processInstanceId = dingClient.startProcessInstance(processCode, user.getUserId(), user.getDeptId(), formComponentValues);
            dingApproval.setProcessInstanceId(processInstanceId);
            return Optional.of(dingApproval);
      }
        return Optional.empty();
    }
    private String buildPurchaseDetailText(PurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }
        var lines = new ArrayList<String>();
        lines.add("物料\t\t颜色\t\t尺码\t\t数量\t\t单价\t\t金额");
        for (var entry : contract.getEntries()) {
            var materialName = entry.getMaterial() != null ? entry.getMaterial().getName() : "";
            var materialColor = entry.getMaterialColor() != null ? entry.getMaterialColor() : "";
            var materialSize = entry.getMaterialSize() != null ? entry.getMaterialSize() : "";
            var quantity = entry.getQuantity() != null ? entry.getQuantity().setScale(2, RoundingMode.HALF_UP).toString().toString() : "0";
            var unitPrice = entry.getUnitPrice() != null ? entry.getUnitPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var amount = entry.getAmount() != null && entry.getAmount().getTotalAmountWithTax() != null
                ? entry.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var line = String.format("%s\t%s\t%s\t%s\t%s\t%s",
                materialName, materialColor, materialSize, quantity, unitPrice, amount);
            lines.add(line);
        }
        return String.join("\n", lines);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvalResult(DingApproval approval) {
       if(PURCHASE_CONTRACT.equals(approval.getBasicInfo().getName())){
           try {
               PurchaseContract contract = purchaseContractRepository.require(approval.getBasicInfo().getId());
               if (contract == null) {
                   log.info("采购合同审批结果处理失败，未找到合同, contractNo: {}, approvalId: {}", approval.getBasicInfo().getId(), approval.getId());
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
}

