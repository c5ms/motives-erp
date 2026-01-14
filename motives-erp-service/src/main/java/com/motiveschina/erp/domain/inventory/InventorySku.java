package com.motiveschina.erp.domain.inventory;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter(AccessLevel.PROTECTED)
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventorySku {

    @Column(name = "unit_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_material_id")
    private Material material;

    @ManyToOne
    @JoinColumn(name = "unit_supplier_id")
    private Supplier supplier;



    // 单件价值
    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    public static InventorySku materialForBulkOrder(Material material,
                                                    BigDecimal unitPrice,
                                                    Long bulkOrderId,
                                                    Long purchaseContractId) {
       var inventoryUnit = new InventorySku();
       inventoryUnit.setType(InventoryType.MATERIAL);
       inventoryUnit.setMaterial(material);
       inventoryUnit.setSupplier(material.getSupplier());
       inventoryUnit.setBulkOrderId(bulkOrderId);
       inventoryUnit.setPurchaseContractId(purchaseContractId);
       inventoryUnit.setUnitPrice(unitPrice);
       return inventoryUnit;
    }

    public BigDecimal totalPriceOf(InventoryQty qty) {
        return this.unitPrice.multiply(qty.getTotalQty());
    }

}
