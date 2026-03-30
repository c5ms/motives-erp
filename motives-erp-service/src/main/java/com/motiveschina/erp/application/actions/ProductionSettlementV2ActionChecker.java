package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.settlement.ProductionSettlementStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class ProductionSettlementV2ActionChecker extends AbstractActionChecker<ProductionSettlement, ProductionSettlementV2Action> {

    @Override
    protected ProductionSettlementV2Action doAuthorize(ProductionSettlement settlement) {
        boolean isDraft = settlement.getStatus() == ProductionSettlementStatus.DRAFT;
        boolean isCanceled = settlement.getStatus() == ProductionSettlementStatus.CANCELED;
        boolean isEffective = settlement.getStatus() == ProductionSettlementStatus.EFFECTIVE;

        var action = new ProductionSettlementV2Action();
        action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
        action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
        return action;
    }
}