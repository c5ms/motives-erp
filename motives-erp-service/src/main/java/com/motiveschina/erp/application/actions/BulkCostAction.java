package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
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
public class BulkCostAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow delete = Allow.deny();

    @Component
    public static class BulkCostActionChecker extends AbstractActionChecker<BulkCost, BulkCostAction> {

        @Override
        protected BulkCostAction doAuthorize(BulkCost cost) {
            boolean isDraft = cost.getStatus() == BulkCostStatus.DRAFT;
            boolean isDraftOrRefuse = cost.getStatus() == BulkCostStatus.DRAFT || cost.getStatus() == BulkCostStatus.REFUSE;
            boolean isEffective = cost.getStatus() == BulkCostStatus.EFFECTIVE;

            var action = new BulkCostAction();
            action.setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"));
            action.setSubmit(Allow.allowWhen(isDraftOrRefuse, "只有草稿或者已撤销可提交"));
            action.setRevoke(Allow.allowWhen(isEffective, "只有生效可撤销"));
            action.setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"));
            return action;
        }
    }
}
