package com.motiveschina.erp.application.manager.support;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ApprovalHandler;
import com.motiveschina.erp.application.manager.PurchaseManager;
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
import java.util.List;
import java.util.Optional;

/**
 * 采购合同审批处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractApprovalHandler
    implements ApprovalHandler<MaterialPurchaseContract> {

    public static final String BUSINESS_TYPE = "采购合同";

    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final PurchaseManager purchaseManager;
    private final DingProperties dingProperties;
    private final DingClient dingClient;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof MaterialPurchaseContract;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return BUSINESS_TYPE.equals(approval.getBasicInfo().getName());
    }

    @Override
    public Optional<DingApproval> startReview(MaterialPurchaseContract contract) {
        var user = (DingUser) ServiceUtils.getCurrentUser();
        var formComponentValues = buildFormValues(contract);
        var processCode = dingProperties.getCode().getPurchase();
        var title = buildTitle(contract);

        var approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(user.getUserId());
        approval.setAllExecutedUserIds(Lists.newArrayList(user.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(contract.getId());
        approval.getBasicInfo().setNo(contract.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        var processInstanceId = dingClient.startProcessInstance(processCode, user.getUserId(), user.getDeptId(), formComponentValues);
        approval.setProcessInstanceId(processInstanceId);

        return Optional.of(approval);
    }

    /**
     * 处理审批结果回调
     * <p>
     * 流程：
     * 1. 从 approval 加载采购合同实体
     * 2. 根据审批状态更新合同状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleResult(DingApproval approval) {
        try {
            Long contractId = approval.getBasicInfo().getId();
            MaterialPurchaseContract contract = materialPurchaseContractRepository.require(contractId);

            if (contract == null) {
                log.warn("采购合同审批结果处理失败，未找到合同, approvalId: {}", approval.getId());
                return;
            }

            processApprovalResult(approval, contract);
            materialPurchaseContractRepository.save(contract);

        } catch (Exception e) {
            log.error("采购合同审批结果处理失败, approvalId: {}", approval.getId(), e);
        }
    }

    private void processApprovalResult(DingApproval approval, MaterialPurchaseContract contract) {
        if (contract.getStatus() != MaterialPurchaseContractStatus.REVIEW) {
            return;
        }

        if (approval.getStatus() == DingApprovalStatus.COMPLETED) {
            if (approval.getResult() == DingApprovalResult.agree) {
                purchaseManager.submitContract(contract);
            } else if (approval.getResult() == DingApprovalResult.refuse) {
                contract.refuse();
            }
        } else if (approval.getStatus() == DingApprovalStatus.TERMINATED) {
            contract.refuse();
        }
    }

    private List<FormComponentValueVo> buildFormValues(MaterialPurchaseContract contract) {
        var formComponentValues = new ArrayList<FormComponentValueVo>();
        String title = buildTitle(contract);

        formComponentValues.add(DingClient.buildTextComponent(title, "标题"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getAmount().getTotalAmountWithTax() != null ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
        formComponentValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));

        var detailText = buildPurchaseDetailText(contract);
        formComponentValues.add(DingClient.buildTextComponent(detailText, "采购明细"));

        return formComponentValues;
    }

    private String buildTitle(MaterialPurchaseContract contract) {
        return "客户" + contract.getCustomer().getShortName() + "&" + contract.getSupplier().getShortName() + "的采购合同";
    }

    private String buildPurchaseDetailText(MaterialPurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }
        var lines = new ArrayList<String>();
        lines.add("物料\t\t颜色\t\t规格\t\t数量\t\t单价\t\t金额");
        for (var entry : contract.getEntries()) {
            var materialName = entry.getMaterial() != null ?
                (StringUtils.isNotBlank(entry.getMaterial().getInvoiceName())
                    ? entry.getMaterial().getInvoiceName()
                    : entry.getMaterial().getCode()) : "";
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
}
