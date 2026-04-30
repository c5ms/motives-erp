package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlementStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class MaterialPurchaseSettlementActionChecker extends AbstractActionChecker<MaterialPurchaseSettlement, MaterialPurchaseSettlementAction> {

    @Override
    protected MaterialPurchaseSettlementAction doAuthorize(MaterialPurchaseSettlement settlement) {
        boolean isDraft = settlement.getStatus() == MaterialPurchaseSettlementStatus.DRAFT;
        boolean isCanceled = settlement.getStatus() == MaterialPurchaseSettlementStatus.CANCELED;
        boolean isEffective = settlement.getStatus() == MaterialPurchaseSettlementStatus.EFFECTIVE;

        var action = new MaterialPurchaseSettlementAction();
        action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
        return action;
    }
}
