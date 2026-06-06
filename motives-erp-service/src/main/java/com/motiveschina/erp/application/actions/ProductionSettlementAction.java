package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.financial.settlement.ProductionSettlement;
import com.motiveschina.erp.domain.financial.settlement.ProductionSettlementStatus;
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
public class ProductionSettlementAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();

    @Component
    public static class ProductionSettlementActionChecker extends AbstractActionChecker<ProductionSettlement, ProductionSettlementAction> {

        @Override
        protected ProductionSettlementAction doAuthorize(ProductionSettlement settlement) {
            boolean isDraft = settlement.getStatus() == ProductionSettlementStatus.DRAFT;
            boolean isCanceled = settlement.getStatus() == ProductionSettlementStatus.CANCELED;
            boolean isEffective = settlement.getStatus() == ProductionSettlementStatus.EFFECTIVE;

            var action = new ProductionSettlementAction();
            action.setEdit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可编辑"));
            action.setSubmit(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可提交"));
            action.setDelete(Allow.allowWhen(isDraft || isCanceled, "只有草稿或已撤销可删除"));
            action.setRevoke(Allow.allowWhen(isEffective, "只有已生效可撤销"));
            return action;
        }
    }
}
