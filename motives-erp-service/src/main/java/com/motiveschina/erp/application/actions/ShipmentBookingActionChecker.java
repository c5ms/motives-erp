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
        boolean isDraft = status == ShipmentBookingStatus.DRAFT;
        boolean isSubmitted = status == ShipmentBookingStatus.SUBMITTED;
        boolean isBooking = status == ShipmentBookingStatus.BOOKING;
        boolean isBooked = status == ShipmentBookingStatus.BOOKED;
        boolean canRevoke = isSubmitted;

        return new ShipmentBookingAction()
            .setEdit(Allow.allowWhen(isDraft, "只有草稿状态可编辑"))
            .setSubmit(Allow.allowWhen(isDraft, "只有草稿状态可提交"))
            .setAccept(Allow.allowWhen(isSubmitted, "只有已提交状态可受理"))
            .setComplete(Allow.allowWhen(isBooking, "只有订舱中状态可确认订舱"))
            .setDelete(Allow.allowWhen(isDraft, "只有草稿状态可删除"))
            .setRevoke(Allow.allowWhen(canRevoke, "只有已提交状态可撤销"))
            .setEditFees(Allow.allowWhen(isBooking || isBooked, "只有订舱中和已订舱状态可编辑费用"))
            .setLinkShipmentOrders(Allow.allowWhen(isDraft, "只有草稿状态可关联出运单"))
            .setArrangeWarehouse(Allow.allowWhen(isBooked, "只有已订舱状态可安排进仓"));
    }
}
