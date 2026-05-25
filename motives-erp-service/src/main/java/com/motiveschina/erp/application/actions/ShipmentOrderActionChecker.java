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
        boolean canRevoke = status == ShipmentOrderStatus.BOOKING
            || status == ShipmentOrderStatus.BOOKED
            || status == ShipmentOrderStatus.SHIPPED;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有待订舱、已订舱、已发货状态可撤销"));
    }
}
