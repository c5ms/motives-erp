package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.exp.ExportOrder;
import com.motiveschina.erp.domain.shipment.exp.ExportOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class ExportOrderActionChecker extends AbstractActionChecker<ExportOrder, ExportOrderAction> {

    @Override
    public ExportOrderAction doAuthorize(ExportOrder order) {
        ExportOrderStatus status = order.getStatus();
        boolean isPending = status.isPending();
        boolean isCompleted = status.isCompleted();

        return new ExportOrderAction()
            .setDelete(Allow.allowWhen(!isCompleted, "已完成不可删除"))
            .setComplete(Allow.allowWhen(isPending, "只有待处理可完成"))
            .setEditWarehouseFields(Allow.allowWhen(isPending, "只有待处理可编辑受理信息"))
            .setRevoke(Allow.allowWhen(isCompleted, "只有已完成可撤销"));
    }
}
