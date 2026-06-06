package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.springframework.stereotype.Component;

/**
 * 大货订单权限控制类
 */
@Getter
@Setter
@Accessors(chain = true)
public class BulkOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();

    @Component
    public static class BulkOrderActionChecker extends AbstractActionChecker<BulkOrder, BulkOrderAction> {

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
}
