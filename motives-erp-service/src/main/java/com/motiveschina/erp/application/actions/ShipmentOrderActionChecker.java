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
        boolean isBooking = status == ShipmentOrderStatus.BOOKING;
        boolean isBooked = status == ShipmentOrderStatus.BOOKED;
        boolean canRevoke = isBooking
            || isBooked
            || status == ShipmentOrderStatus.SHIPPED;

        return new ShipmentOrderAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有待订舱、已订舱、已发货状态可撤销"))
            .setEditEstimatedGoods(Allow.allowWhen(isDraft, "只有草稿状态可编辑预计数量"))
            .setEditActualGoods(Allow.allowWhen(isBooking || isBooked, "只有待订舱和已订舱状态可编辑实际数量"))
            .setEditFees(Allow.allowWhen(isBooking || isBooked, "只有待订舱和已订舱状态可编辑费用"))
            .setEditStockInfo(Allow.allowWhen(isBooking || isBooked, "只有待订舱和已订舱状态可入仓"))
            .setMarkBooked(Allow.allowWhen(isBooking, "只有待订舱状态可安排进舱"))
            .setMarkShipped(Allow.allowWhen(isBooked, "只有已订舱状态可标记发货"));
    }
}
