package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus;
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
public class ExportOrderAction implements Action {

    private Allow delete = Allow.deny();

    private Allow complete = Allow.deny();

    private Allow editWarehouseFields = Allow.deny();

    private Allow revoke = Allow.deny();

    private Allow cancel = Allow.deny();

    @Component
    public static class ExportOrderActionChecker extends AbstractActionChecker<ExportOrder, ExportOrderAction> {

        @Override
        public ExportOrderAction doAuthorize(ExportOrder order) {
            ExportOrderStatus status = order.getStatus();
            boolean isPending = status.isPending();
            boolean isCompleted = status.isCompleted();

            return new ExportOrderAction()
                .setDelete(Allow.allowWhen(!isCompleted, "已完成不可删除"))
                .setComplete(Allow.allowWhen(isPending, "只有待处理可完成"))
                .setEditWarehouseFields(Allow.allowWhen(isPending, "只有待处理可编辑受理信息"))
                .setRevoke(Allow.allowWhen(isCompleted, "只有已完成可撤销"))
                .setCancel(Allow.allowWhen(!isCompleted && !status.isRejected(), "只有处理中可退单"));
        }
    }
}
