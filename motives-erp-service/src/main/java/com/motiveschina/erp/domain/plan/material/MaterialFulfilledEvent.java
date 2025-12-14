package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.framework.core.DomainEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MaterialFulfilledEvent implements DomainEvent {

    private final MaterialFulfillment fulfillment;

    public static MaterialFulfilledEvent of(MaterialFulfillment fulfillment) {
        return new MaterialFulfilledEvent(fulfillment);
    }
}
