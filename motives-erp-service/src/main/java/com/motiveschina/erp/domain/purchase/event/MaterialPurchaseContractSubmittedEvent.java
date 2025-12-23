package com.motiveschina.erp.domain.purchase.event;

import com.motiveschina.erp.domain.purchase.MaterialPurchaseOrder;
import com.motiveschina.erp.framework.core.DomainEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MaterialPurchaseContractSubmittedEvent  implements DomainEvent {

    private final MaterialPurchaseOrder purchaseOrder;

    public static MaterialPurchaseContractSubmittedEvent of(MaterialPurchaseOrder purchaseOrder) {
        return new MaterialPurchaseContractSubmittedEvent(purchaseOrder);
    }

}
