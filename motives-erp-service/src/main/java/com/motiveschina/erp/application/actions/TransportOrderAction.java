package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.brokerage.TransportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.TransportOrderStatus;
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
public class TransportOrderAction implements Action {

    private Allow edit = Allow.deny();

    private Allow delete = Allow.deny();

    private Allow complete = Allow.deny();

    private Allow revoke = Allow.deny();

    private Allow editFees = Allow.deny();

    @Component
    public static class TransportOrderActionChecker extends AbstractActionChecker<TransportOrder, TransportOrderAction> {

        @Override
        public TransportOrderAction doAuthorize(TransportOrder order) {
            TransportOrderStatus status = order.getStatus();
            boolean isDraft = status.isDraft();
            boolean isCompleted = status.isCompleted();

            return new TransportOrderAction()
                .setEdit(Allow.allowWhen(isDraft, "只有草稿可编辑"))
                .setDelete(Allow.allowWhen(isDraft, "只有草稿可删除"))
                .setComplete(Allow.allowWhen(isDraft, "只有草稿可完成"))
                .setRevoke(Allow.allowWhen(isCompleted, "只有已完成可撤销"))
                .setEditFees(Allow.allowWhen(isDraft, "只有草稿可编辑费用"));
        }
    }
}
