package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.purchase.PurchaseSampleApplication;
import com.motiveschina.erp.domain.purchase.PurchaseSampleApplicationStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Accessors(chain = true)
public class PurchaseSampleApplicationAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow approve = Allow.deny();
    private Allow reject = Allow.deny();
    private Allow purchaseConfirm = Allow.deny();

    @Component
    public static class PurchaseSampleApplicationActionChecker extends AbstractActionChecker<PurchaseSampleApplication, PurchaseSampleApplicationAction> {

        @Override
        protected PurchaseSampleApplicationAction doAuthorize(PurchaseSampleApplication entity) {
            PurchaseSampleApplicationStatus status = entity.getStatus();
            boolean isDraft = status == PurchaseSampleApplicationStatus.DRAFT;
            boolean isSubmitted = status == PurchaseSampleApplicationStatus.SUBMITTED;
            boolean isRejected = status == PurchaseSampleApplicationStatus.REJECTED;
            boolean isPurchaseConfirmed = status == PurchaseSampleApplicationStatus.PURCHASE_CONFIRMED;

            // 规则：审批权限判断 - 客户指定=是时从SUBMITTED审批，客户指定=否时从PURCHASE_CONFIRMED审批
            boolean canApprove = (Boolean.TRUE.equals(entity.getCustomerDesignated()) && isSubmitted)
                || (Boolean.FALSE.equals(entity.getCustomerDesignated()) && isPurchaseConfirmed);

            // 规则：采购确认权限判断 - 客户指定=否且SUBMITTED状态
            boolean canPurchaseConfirm = Boolean.FALSE.equals(entity.getCustomerDesignated()) && isSubmitted;

            // 规则：客户指定=否且已提交可编辑（提交后可修改基础信息和样料明细）
            boolean canEditWhenSubmitted = Boolean.FALSE.equals(entity.getCustomerDesignated()) && isSubmitted;

            return new PurchaseSampleApplicationAction()
                .setEdit(Allow.allowWhen(isDraft || isRejected || canEditWhenSubmitted, "只有草稿、已拒绝或客户指定=否且已提交可编辑"))
                .setSubmit(Allow.allowWhen(isDraft || isRejected, "只有草稿或已拒绝可提交"))
                .setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"))
                .setRevoke(Allow.allowWhen(isSubmitted || isPurchaseConfirmed, "只有已提交或采购确认可撤回"))
                .setApprove(Allow.allowWhen(canApprove, "只有符合条件的申请可审批通过"))
                .setReject(Allow.allowWhen(canApprove, "只有符合条件的申请可审批拒绝"))
                .setPurchaseConfirm(Allow.allowWhen(canPurchaseConfirm, "只有客户指定=否且已提交可采购确认"));
        }
    }
}
