package com.motiveschina.erp.application.actions;

import com.motiveschina.erp.framework.core.action.Action;
import com.motiveschina.erp.framework.core.action.Allow;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TariffSettlementAction implements Action {

    private Allow edit = Allow.deny();
    private Allow submit = Allow.deny();
    private Allow delete = Allow.deny();
    private Allow revoke = Allow.deny();
    private Allow addShipment = Allow.deny();
    private Allow removeShipment = Allow.deny();
    private Allow attachPayment = Allow.deny();
    private Allow detachPayment = Allow.deny();
}