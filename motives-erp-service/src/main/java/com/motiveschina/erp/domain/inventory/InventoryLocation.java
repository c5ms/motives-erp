package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.Supplier;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryLocation {

    @Column(name = "loc_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryLocationType type;

    // 所在工厂
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loc_factory_id")
    private Factory factory;


    // 供应商id，采购订单上的供应商
    @JoinColumn(name = "loc_supplier_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Supplier supplier;

    public static InventoryLocation factory(Factory factory) {
        var inventoryLocation = new InventoryLocation();
        inventoryLocation.type = InventoryLocationType.FACTORY;
        inventoryLocation.factory = factory;
        return inventoryLocation;
    }

    public static InventoryLocation supplier(Supplier supplier) {
        var inventoryLocation = new InventoryLocation();
        inventoryLocation.type = InventoryLocationType.SUPPLIER;
        inventoryLocation.supplier = supplier;
        return inventoryLocation;
    }

}
