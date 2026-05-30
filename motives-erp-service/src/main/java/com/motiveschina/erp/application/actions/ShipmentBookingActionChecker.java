package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
import com.motiveschina.erp.framework.core.action.AbstractActionChecker;
import com.motiveschina.erp.framework.core.action.Allow;
import org.springframework.stereotype.Component;

@Component
public class ShipmentBookingActionChecker extends AbstractActionChecker<ShipmentBooking, ShipmentBookingAction> {

    @Override
    protected ShipmentBookingAction doAuthorize(ShipmentBooking booking) {
        ShipmentBookingStatus status = booking.getStatus();
        boolean isDraft = status.isDraft();
        boolean isPending = status.isPending();
        boolean isWarehouseArranging = status.isWarehouseArranging();
        boolean isWarehoused = status.isWarehoused();
        boolean isCompleted = status.isCompleted();
        boolean canRevoke = isWarehouseArranging || isWarehoused || isCompleted;

        return new ShipmentBookingAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setArrangeWarehouse(Allow.allowWhen(isPending, "只有待订舱状态可安排进仓"))
            .setConfirmWarehoused(Allow.allowWhen(isWarehouseArranging, "只有待进仓状态可确认进仓"))
            .setComplete(Allow.allowWhen(isWarehoused, "只有已进仓状态可完成"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有待进仓/已进仓/已完成状态可撤销"))
            .setEditFees(Allow.allowWhen(isWarehouseArranging || isWarehoused || isCompleted, "只有待进仓/已进仓/已完成状态可编辑费用"))
            .setLinkShipmentOrders(Allow.allowWhen(isDraft, "只有草稿状态可关联出运单"));
    }
}
