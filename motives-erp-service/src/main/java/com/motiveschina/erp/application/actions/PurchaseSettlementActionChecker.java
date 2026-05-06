package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class PurchaseSettlementActionChecker extends AbstractActionChecker<PurchaseSettlement, PurchaseSettlementAction> {

    @Override
    protected PurchaseSettlementAction doAuthorize(PurchaseSettlement settlement) {
        boolean isDraft = settlement.getStatus() == PurchaseSettlementStatus.DRAFT;
        boolean isCanceled = settlement.getStatus() == PurchaseSettlementStatus.CANCELED;
        boolean isEffective = settlement.getStatus() == PurchaseSettlementStatus.EFFECTIVE;

        var action = new PurchaseSettlementAction();
        action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
        return action;
    }
}
