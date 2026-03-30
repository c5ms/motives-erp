package com.motiveschina.erp.application.service.handler;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.service.manager.ApprovalHandler;
import com.motiveschina.erp.application.service.manager.PurchaseManager;
import com.motiveschina.erp.application.service.manager.SettlementManager;
import com.motiveschina.erp.application.service.support.DingClient;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.sys.user.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Optional;


@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractApprovalHandler implements ApprovalHandler {

    public final static String PURCHASE_CONTRACT = "采购合同";
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final PurchaseManager purchaseManager;
    private final SettlementManager settlementManager;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public Optional<DingApproval> startReview(AbstractDomainRoot domain, DingUser user) {
        if (domain instanceof MaterialPurchaseContract contract) {
            var formComponentValues = new ArrayList<OapiProcessinstanceCreateRequest.FormComponentValueVo>();
            var processCode = dingProperties.getCode().getPurchase();
            String title = "客户" + contract.getCustomer().getShortName() +
                           "&" +
                           contract.getSupplier().getShortName() +
                           "的采购合同";
            formComponentValues.add(DingClient.buildTextComponent(title, "标题"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getAmount().getTotalAmountWithTax() != null
                ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
            formComponentValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));
            var detailText = buildPurchaseDetailText(contract);
            formComponentValues.add(DingClient.buildTextComponent(detailText, "采购明细"));

            var dingApproval = new DingApproval();
            dingApproval.setProcessCode(processCode);
            dingApproval.setTitle(title);
            dingApproval.setOriginatorUserId(user.getUserId());
            dingApproval.setAllExecutedUserIds(Lists.newArrayList(user.getUserId()));
            dingApproval.setStatus(DingApprovalStatus.RUNNING);
            dingApproval.getBasicInfo().setId(contract.getId());
            dingApproval.getBasicInfo().setNo(contract.getNo());
            dingApproval.getBasicInfo().setName(PURCHASE_CONTRACT);
            //发起钉钉审批
            String processInstanceId = dingClient.startProcessInstance(processCode, user.getUserId(), user.getDeptId(), formComponentValues);
            dingApproval.setProcessInstanceId(processInstanceId);
            return Optional.of(dingApproval);
        }
        return Optional.empty();
    }

    private String buildPurchaseDetailText(MaterialPurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }
        var lines = new ArrayList<String>();
        lines.add("物料\t\t颜色\t\t规格\t\t数量\t\t单价\t\t金额");
        for (var entry : contract.getEntries()) {
            var materialName = entry.getMaterial() != null ?
                (StringUtils.isNotBlank(entry.getMaterial().getInvoiceName()) ? entry.getMaterial().getInvoiceName() : entry.getMaterial().getCode()) : "";
            var materialColor = entry.getMaterial().getColor() != null ? entry.getMaterial().getColor() : "";
            var materialSize = entry.getMaterial().getSpecification() != null ? entry.getMaterial().getSpecification() : "";
            var quantity = entry.getPurchaseQty() != null ? entry.getPurchaseQty().setScale(2, RoundingMode.HALF_UP).toString() : "0";
            var unitPrice = entry.getContractUnitPrice() != null ? entry.getContractUnitPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var amount = entry.getPurchaseAmount() != null ? entry.getPurchaseAmount().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            var line = String.format("%s\t%s\t%s\t%s\t%s\t%s",
                materialName, materialColor, materialSize, quantity, unitPrice, amount);
            lines.add(line);
        }
        return String.join("\n", lines);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvalResult(DingApproval approval) {
        if (PURCHASE_CONTRACT.equals(approval.getBasicInfo().getName())) {
            try {
                MaterialPurchaseContract contract = materialPurchaseContractRepository.require(approval.getBasicInfo().getId());
                if (contract == null) {
                    var basicNo = Optional.ofNullable(approval.getBasicInfo())
                        .map(info -> info.getNo() != null ? info.getNo().toString() : null)
                        .orElse(null);
                    log.info("采购合同审批结果处理失败，未找到合同, no: {}, approvalId: {}", basicNo, approval.getId());
                    return;
                }
                if (MaterialPurchaseContractStatus.REVIEW == contract.getStatus()) {
                    if (DingApprovalStatus.COMPLETED == approval.getStatus()) {
                        if (approval.getResult() == DingApprovalResult.agree) {
                            // 合同生效
                            purchaseManager.submitContract(contract);

                            //生成结算单
                            settlementManager.generatePurchaseSettlement(contract);

                        } else if (approval.getResult() == DingApprovalResult.refuse) {
                            contract.refuse();
                        }
                    } else if (DingApprovalStatus.TERMINATED == approval.getStatus()) {
                        contract.refuse();
                    }
                    materialPurchaseContractRepository.save(contract);
                }
            } catch (Exception e) {
                //todo 钉钉机器人通知错误
                var basicNo = Optional.ofNullable(approval.getBasicInfo())
                    .map(info -> info.getNo() != null ? info.getNo().toString() : null)
                    .orElse(null);
                log.error("采购合同审批结果处理失败, no: {}, approvalId: {}", basicNo, approval.getId(), e);
            }
        }
    }
}

