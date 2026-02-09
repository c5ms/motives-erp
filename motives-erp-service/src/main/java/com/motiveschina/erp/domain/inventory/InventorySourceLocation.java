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
public class InventorySourceLocation {

    @Column(name = "location_type")
    @Enumerated(EnumType.STRING)
    private InventoryLocationType type;

    // 所在工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_factory_id")
    private Factory factory;


    public static InventorySourceLocation factory(Factory factory) {
        var inventoryLocation = new InventorySourceLocation();
        inventoryLocation.type = InventoryLocationType.FACTORY;
        inventoryLocation.factory = factory;
        return inventoryLocation;
    }

}
