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
public class ShipmentOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow ship = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow editEstimatedGoods = Allow.deny();
    private Allow editActualGoods = Allow.deny();
    private Allow editStockInfo = Allow.deny();
    private Allow markCompleted = Allow.deny();
    private Allow createBooking = Allow.deny();
    private Allow createExportOrder = Allow.deny();

}
