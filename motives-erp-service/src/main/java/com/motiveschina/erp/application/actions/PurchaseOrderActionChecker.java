package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;


@Component
public class PurchaseOrderActionChecker extends AbstractActionChecker<PurchaseOrder, PurchaseOrderAction> {

    @Override
    protected PurchaseOrderAction doAuthorize(PurchaseOrder contract) {
        PurchaseOrderStatus status = contract.getStatus();
        boolean isDraftOrRevokedOrRefused =
            status == PurchaseOrderStatus.DRAFT ||
            status == PurchaseOrderStatus.REVOKED ||
            status == PurchaseOrderStatus.REFUSED;

        boolean isEffective =
            status == PurchaseOrderStatus.EFFECTIVE;

        return new PurchaseOrderAction()
            .setEdit(Allow.allowWhen(isDraftOrRevokedOrRefused, "只有草稿、撤销或拒绝状态的合同可编辑"))
            .setSubmit(Allow.allowWhen(isDraftOrRevokedOrRefused, "只有草稿、撤销或拒绝状态的合同可提交"))
            .setDelete(Allow.allowWhen(isDraftOrRevokedOrRefused, "只有草稿、撤销或拒绝状态的合同可删除"))
            .setReview(Allow.allowWhen(isDraftOrRevokedOrRefused, "只有草稿、撤销或拒绝状态的合同可审核"))
            .setRevoke(Allow.allowWhen(isEffective, "只有已生效状态的合同可撤销"))
            .setInvalidate(Allow.allowWhen(isEffective, "只有已生效状态的合同可作废"))
            .setRegenerateContract(Allow.allowWhen(isDraftOrRevokedOrRefused, "只有草稿、撤销或拒绝状态的合同可重新生成"));
    }
}
