package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class BulkShipmentCostActionChecker extends AbstractActionChecker<BulkShipmentCost, BulkShipmentCostAction> {

    @Override
    protected BulkShipmentCostAction doAuthorize(BulkShipmentCost cost) {
        boolean isDraft = cost.getStatus() == BulkShipmentCostStatus.DRAFT;
        boolean isSubmitted = cost.getStatus() == BulkShipmentCostStatus.SUBMITTED;
        boolean isEffective = cost.getStatus() == BulkShipmentCostStatus.EFFECTIVE;

        var action = new BulkShipmentCostAction();
        action.setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"));
        action.setSubmit(Allow.allowWhen(isDraft, "只有草稿可提交"));
        action.setEffect(Allow.allowWhen(isSubmitted, "只有已提交可生效"));
        action.setRevoke(Allow.allowWhen(isEffective, "只有生效可撤销"));
        action.setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"));
        return action;
    }
}
