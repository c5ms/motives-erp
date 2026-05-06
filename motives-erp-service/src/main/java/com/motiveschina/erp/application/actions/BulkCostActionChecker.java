package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.cost.BulkCost;
import com.motiveschina.erp.domain.bulk.cost.BulkCostStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class BulkCostActionChecker extends AbstractActionChecker<BulkCost, BulkCostAction> {

    @Override
    protected BulkCostAction doAuthorize(BulkCost cost) {
        boolean isDraft = cost.getStatus() == BulkCostStatus.DRAFT;
        boolean isEffective = cost.getStatus() == BulkCostStatus.EFFECTIVE;

        var action = new BulkCostAction();
        action.setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft, "只有草稿可提交"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有生效可撤销"));
        action.setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"));
        return action;
    }
}
