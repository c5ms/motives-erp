package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.domain.shipment.logistics.ShipmentBooking;
import com.motiveschina.erp.domain.shipment.logistics.ShipmentBookingStatus;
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
public class ShipmentBookingAction implements Action {

    private Allow edit = Allow.deny();

    private Allow delete = Allow.deny();

    private Allow arrangeWarehouse = Allow.deny();

    private Allow confirmWarehoused = Allow.deny();

    private Allow complete = Allow.deny();

    private Allow revoke = Allow.deny();

    private Allow editFees = Allow.deny();

    private Allow editWarehouseFields = Allow.deny();

    private Allow linkShipmentOrders = Allow.deny();

    private Allow cancel = Allow.deny();

    @Component
    public static class ShipmentBookingActionChecker extends AbstractActionChecker<ShipmentBooking, ShipmentBookingAction> {

        @Override
        public ShipmentBookingAction doAuthorize(ShipmentBooking booking) {
            ShipmentBookingStatus status = booking.getStatus();
            boolean isPending = status.isPending();
            boolean isWarehousing = status.isWarehousing();
            boolean isWarehoused = status.isWarehoused();
            boolean isCompleted = status.isCompleted();
            boolean canRevoke = isWarehousing || isWarehoused || isCompleted;
            boolean canEditWarehouseFields = isWarehousing || isWarehoused || isCompleted;

            return new ShipmentBookingAction()
                .setEdit(Allow.deny())
                .setArrangeWarehouse(Allow.allowWhen(isPending, "只有待订舱可安排进仓"))
                .setConfirmWarehoused(Allow.allowWhen(isWarehousing, "只有待进仓可确认进仓"))
                .setComplete(Allow.allowWhen(isWarehoused, "只有已进仓可完成"))
                .setDelete(Allow.allowWhen(!isCompleted, "已完成不可删除"))
                .setRevoke(Allow.allowWhen(canRevoke, "只有待进仓/已进仓/已完成可撤销"))
                .setEditFees(Allow.allowWhen(canEditWarehouseFields, "只有待进仓/已进仓/已完成可编辑费用"))
                .setEditWarehouseFields(Allow.allowWhen(canEditWarehouseFields, "只有待进仓/已进仓/已完成可编辑船务字段"))
                .setLinkShipmentOrders(Allow.allowWhen(isPending, "只有待订舱可关联出运单"))
                .setCancel(Allow.allowWhen(!isCompleted && !status.isCancelled(), "只有处理中可退单"));
        }
    }
}
