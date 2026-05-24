package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrder;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentOrderStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class ShipmentOrderActionChecker extends AbstractActionChecker<ShipmentOrder, ShipmentOrderAction> {

    @Override
    protected ShipmentOrderAction doAuthorize(ShipmentOrder shipmentOrder) {
        ShipmentOrderStatus status = shipmentOrder.getStatus();
        boolean isDraft = status == ShipmentOrderStatus.DRAFT;
        boolean isBooked = status == ShipmentOrderStatus.BOOKED;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setRevoke(Allow.allowWhen(isBooked, "只有已订舱状态可撤销"));
    }
}
