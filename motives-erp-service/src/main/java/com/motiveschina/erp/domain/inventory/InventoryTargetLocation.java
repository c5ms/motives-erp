package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.partner.Factory;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryTargetLocation {

    @Column(name = "target_location_type")
    @Enumerated(EnumType.STRING)
    private InventoryLocationType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_location_factory_id")
    private Factory factory;


    public static InventoryTargetLocation factory(Factory factory) {
        var inventoryLocation = new InventoryTargetLocation();
        inventoryLocation.type = InventoryLocationType.FACTORY;
        inventoryLocation.factory = factory;
        return inventoryLocation;
    }

}
