package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;


@Component
public class BulkOrderActionChecker extends AbstractActionChecker<BulkOrder, BulkOrderAction> {

    @Override
    protected BulkOrderAction doAuthorize(BulkOrder order) {
        boolean isDraft = order.getStatus() == BulkOrderStatus.DRAFT;
        boolean isEffective = order.getStatus() == BulkOrderStatus.EFFECTIVE;
        boolean isDelivered = order.getStatus() == BulkOrderStatus.DELIVERED;
        boolean isRevoked = order.getStatus() == BulkOrderStatus.REVOKED;

        var permission = new BulkOrderAction();
        permission.setEdit(Allow.allow());
        permission.setSubmit(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可提交"));
        permission.setDelete(Allow.allowWhen(isDraft || isRevoked, "只有草稿或已撤销可删除"));
        permission.setRevoke(Allow.allowWhen(isEffective || isDelivered, "只有生效或已走货状态可撤销"));
        return permission;
    }
}
