package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class ShipmentOrderAction implements Action {

    private Allow edit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow complete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow editGoods = Allow.deny();
    private Allow editFees = Allow.deny();
    private Allow createBooking = Allow.deny();
    private Allow createExportOrder = Allow.deny();
    private Allow createReceipt = Allow.deny();

}