package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryUnit {

    @Column(name = "unit_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryUnitType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_material_id")
    private Material material;

    @ManyToOne
    @JoinColumn(name = "unit_supplier_id")
    private Supplier supplier;

    // 单件价值
    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    public static InventoryUnit material(Material material,   BigDecimal unitPrice) {
        var inventoryUnit = new InventoryUnit();
        inventoryUnit.setType(InventoryUnitType.MATERIAL);
        inventoryUnit.setMaterial(material);
        inventoryUnit.setSupplier(material.getSupplier());
        inventoryUnit.setUnitPrice(unitPrice);
        return inventoryUnit;
    }

    public BigDecimal totalPriceOf(InventoryQty qty) {
        return this.unitPrice.multiply(qty.getTotalQty());
    }

}
