package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

/**
 * 采购单权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class PurchaseOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow review = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow invalidate = Allow.deny();
    private Allow regenerateContract = Allow.deny();

    @Component
    public static class PurchaseOrderActionChecker extends AbstractActionChecker<PurchaseOrder, PurchaseOrderAction> {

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
}
