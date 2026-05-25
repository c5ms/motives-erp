package com.motiveschina.erp.application.manager.review;

import cn.hutool.core.util.StrUtil;
import com.dingtalk.api.request.OapiProcessinstanceCreateRequest.FormComponentValueVo;
import com.google.common.collect.Lists;
import com.motiveschina.erp.application.common.DingProperties;
import com.motiveschina.erp.application.infra.DingClient;
import com.motiveschina.erp.application.infra.ServiceUtils;
import com.motiveschina.erp.application.manager.PurchaseManager;
import com.motiveschina.erp.application.manager.ReviewHandler;
import com.motiveschina.erp.domain.approval.DingApproval;
import com.motiveschina.erp.domain.approval.DingApprovalResult;
import com.motiveschina.erp.domain.approval.DingApprovalStatus;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderRepository;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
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
 * 采购单审批处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PurchaseOrderReviewHandler implements ReviewHandler<PurchaseOrder> {

    private final PurchaseOrderRepository materialPurchaseContractRepository;
    private final PurchaseManager purchaseManager;
    private final DingProperties dingProperties;

    @Override
    public boolean supports(AbstractDomainRoot domain) {
        return domain instanceof PurchaseOrder;
    }

    @Override
    public boolean supports(DingApproval approval) {
        return StrUtil.equals(approval.getBasicInfo().getNo().getType(), DomainConstants.BIZ_MATERIAL_PURCHASE_CONTRACT);
    }

    @Override
    public PurchaseOrder retrieveDomain(DingApproval approval) {
        Long contractId = approval.getBasicInfo().getId();
        return materialPurchaseContractRepository.require(contractId);
    }


    @Override
    public List<FormComponentValueVo> toDingForm(PurchaseOrder purchaseOrder) {
        List<FormComponentValueVo> formValues = new ArrayList<>();
        formValues.add(DingClient.buildTextComponent(buildTitle(purchaseOrder), "标题"));
        formValues.add(DingClient.buildTextComponent(purchaseOrder.getNo() != null ? purchaseOrder.getNo().toString() : "", "合同编号"));
        formValues.add(DingClient.buildTextComponent(purchaseOrder.getAmount().getTotalAmountWithTax() != null ? purchaseOrder.getAmount().getTotalAmountWithTax().setScale(2, RoundingMode.HALF_UP).toString() : "0.00", "完税金额"));
        formValues.add(DingClient.buildTextComponent(purchaseOrder.getCustomer() != null ? purchaseOrder.getCustomer().getShortName() : "", "客户"));
        formValues.add(DingClient.buildTextComponent(purchaseOrder.getSupplier() != null ? purchaseOrder.getSupplier().getShortName() : "", "供应商"));
        formValues.add(DingClient.buildTextComponent(buildPurchaseDetailText(purchaseOrder), "采购明细"));
        return formValues;
    }


    @Override
    public DingApproval toDingApproval(PurchaseOrder purchaseOrder) {
        DingUser dingUser = ServiceUtils.getDingUser();
        String processCode = dingProperties.getCode().getPurchase();
        String title = buildTitle(purchaseOrder);

        DingApproval approval = new DingApproval();
        approval.setProcessCode(processCode);
        approval.setTitle(title);
        approval.setOriginatorUserId(dingUser.getUserId());
        approval.setOriginatorDeptId(dingUser.getDeptId());
        approval.setAllExecutedUserIds(Lists.newArrayList(dingUser.getUserId()));
        approval.setStatus(DingApprovalStatus.RUNNING);
        approval.getBasicInfo().setId(purchaseOrder.getId());
        approval.getBasicInfo().setNo(purchaseOrder.getNo());

        return approval;
    }


    @Override
    public void start(PurchaseOrder purchaseOrder) {
        purchaseOrder.setStatus(PurchaseOrderStatus.REVIEWING);
        materialPurchaseContractRepository.save(purchaseOrder);
    }

    @Override
    public void terminate(PurchaseOrder purchaseOrder) {
        purchaseManager.revokeOrder(purchaseOrder);
    }

    @Override
    public void refuse(PurchaseOrder purchaseOrder) {
        purchaseManager.revokeOrder(purchaseOrder);
    }

    @Override
    public void agree(PurchaseOrder purchaseOrder) {
        purchaseManager.submitOrder(purchaseOrder);
    }



    private String buildTitle(PurchaseOrder contract) {
        return String.format("客户%s&%s的采购单", contract.getCustomer().getShortName(), contract.getSupplier().getShortName());
    }

    private String buildPurchaseDetailText(PurchaseOrder contract) {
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
