package com.motiveschina.erp.application.manager.review;

import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractStatus;
import com.motiveschina.erp.domain.sys.user.identity.DingUser;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购合同审批处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MaterialPurchaseContractReviewHandler implements ReviewHandler<MaterialPurchaseContract> {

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
    public DingApproval startReview(MaterialPurchaseContract contract) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getPurchase();
        String title = buildTitle(contract);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(contract.getId());
        approval.getBasicInfo().setNo(contract.getNo());
        approval.getBasicInfo().setName(BUSINESS_TYPE);

        List<FormComponentValueVo> formValues = buildFormValues(contract);
        String processInstanceId = dingClient.startProcessInstance(processCode, dingUser.getUserId(), dingUser.getDeptId(), formValues);
        approval.setProcessInstanceId(processInstanceId);

        contract.setStatus(MaterialPurchaseContractStatus.REVIEW);
        materialPurchaseContractRepository.save(contract);

        return approval;
    }

    @Override
    public void handleResult(DingApproval approval) {
        Long contractId = approval.getBasicInfo().getId();
        MaterialPurchaseContract contract = materialPurchaseContractRepository.require(contractId);

        if (contract == null) {
            throw BusinessException.of(String.format("未找到采购合同, contractId=%s, approvalId=%s", contractId, approval.getId()));
        }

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

        materialPurchaseContractRepository.save(contract);
    }

    @Override
    public void revokeReview(MaterialPurchaseContract contract, DingApproval approval) {
        if (contract.getStatus() == MaterialPurchaseContractStatus.REVIEW) {
            contract.refuse();
            materialPurchaseContractRepository.save(contract);
        } else if (contract.getStatus() == MaterialPurchaseContractStatus.EFFECTIVE) {
            purchaseManager.revokeContract(contract);
        } else {
            throw BusinessException.of("只有审批中或已生效的合同可撤销");
        }
    }

    private List<FormComponentValueVo> buildFormValues(MaterialPurchaseContract contract) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(contract), "标题"));
        formValues.add(DingClient.buildTextComponent(contract.getNo() != null ? contract.getNo().toString() : "", "合同编号"));
        formValues.add(DingClient.buildTextComponent(contract.getAmount().getTotalAmountWithTax() != null ? contract.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
        formValues.add(DingClient.buildTextComponent(contract.getCustomer() != null ? contract.getCustomer().getShortName() : "", "客户"));
        formValues.add(DingClient.buildTextComponent(contract.getSupplier() != null ? contract.getSupplier().getShortName() : "", "供应商"));
        formValues.add(DingClient.buildTextComponent(buildPurchaseDetailText(contract), "采购明细"));
        return formValues;
    }

    private String buildTitle(MaterialPurchaseContract contract) {
        return String.format("客户%s&%s的采购合同", contract.getCustomer().getShortName(), contract.getSupplier().getShortName());
    }

    private String buildPurchaseDetailText(MaterialPurchaseContract contract) {
        if (CollectionUtils.isEmpty(contract.getEntries())) {
            return "";
        }

        List<String> lines = new ArrayList<>();
        lines.add("物料\t\t颜色\t\t规格\t\t数量\t\t单价\t\t金额");

        for (var entry : contract.getEntries()) {
            String materialName = entry.getMaterial() != null ? (StringUtils.isNotBlank(entry.getMaterial().getInvoiceName()) ? entry.getMaterial().getInvoiceName() : entry.getMaterial().getCode()) : "";
            String materialColor = entry.getMaterial().getColor() != null ? entry.getMaterial().getColor() : "";
            String materialSize = entry.getMaterial().getSpecification() != null ? entry.getMaterial().getSpecification() : "";
            String quantity = entry.getPurchaseQty() != null ? entry.getPurchaseQty().setScale(2, RoundingMode.HALF_UP).toString() : "0";
            String unitPrice = entry.getContractUnitPrice() != null ? entry.getContractUnitPrice().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            String amount = entry.getPurchaseAmount() != null ? entry.getPurchaseAmount().setScale(2, RoundingMode.HALF_UP).toString() : "0.00";
            lines.add(String.format("%s\t%s\t%s\t%s\t%s\t%s", materialName, materialColor, materialSize, quantity, unitPrice, amount));
        }

        return String.join("\n", lines);
    }
}
