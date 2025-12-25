package com.motiveschina.erp.domain.purchasev2.event;

import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.domain.purchasev2.PurchaseContract;
import com.motiveschina.erp.framework.core.DomainEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PurchaseContractSubmittedEvent implements DomainEvent {

    private final PurchaseContract contract;

    public static PurchaseContractSubmittedEvent of(PurchaseContract contract) {
        return new PurchaseContractSubmittedEvent(contract);
    }

}
