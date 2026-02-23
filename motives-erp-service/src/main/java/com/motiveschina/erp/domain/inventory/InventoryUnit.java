package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Supplier;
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

    @Column(name = "unit_type")
    @Enumerated(EnumType.STRING)
    private InventoryUnitType type;

    @ManyToOne
    @JoinColumn(name = "unit_material_id")
    private Material material;

    @ManyToOne
    @JoinColumn(name = "unit_supplier_id")
    private Supplier supplier;

    // 单件价值
    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    @Column(name = "unit_style_no", length = 200)
    private String styleNo;

    @Column(name = "unit_color", length = 100)
    private String color;

    @Column(name = "unit_size", length = 50)
    private String size;

    public static InventoryUnit material(Material material, BigDecimal unitPrice) {
        var inventoryUnit = new InventoryUnit();
        inventoryUnit.setType(InventoryUnitType.MATERIAL);
        inventoryUnit.setMaterial(material);
        inventoryUnit.setSupplier(material.getSupplier());
        inventoryUnit.setUnitPrice(unitPrice);
        return inventoryUnit;
    }

    public static InventoryUnit sampleGarment(String styleNo) {
        var u = new InventoryUnit();
        u.setType(InventoryUnitType.SAMPLE_GARMENT);
        u.setStyleNo(styleNo);
        u.setUnitPrice(BigDecimal.ZERO);
        return u;
    }

    public BigDecimal totalPriceOf(InventoryQty qty) {
        var price = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        return price.multiply(qty.getTotalQty());
    }

}
