package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "factory_material_return_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class FactoryMaterialReturnItem extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_material_return_id", nullable = false)
    private FactoryMaterialReturn factoryMaterialReturn;

    @Column(name = "inventory_id")
    private Long inventoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "current_stock_qty")
    private Integer currentStockQty;

    @Column(name = "production_use_qty")
    private Integer productionUseQty;

    @Column(name = "remainder_qty")
    private Integer remainderQty;

    @Column(name = "actual_stock_qty")
    private Integer actualStockQty;

    @Column(name = "remainder_ratio", precision = 5, scale = 2)
    private BigDecimal remainderRatio;

    @Column(name = "remark", length = 500)
    private String remark;

    public static FactoryMaterialReturnItem create(FactoryMaterialReturn factoryMaterialReturn, Inventory inventory) {
        var item = new FactoryMaterialReturnItem();
        item.factoryMaterialReturn = factoryMaterialReturn;
        item.inventoryId = inventory.getId();
        item.material = inventory.getUnit() != null ? inventory.getUnit().getMaterial() : null;
        item.supplier = inventory.getUnit() != null ? inventory.getUnit().getSupplier() : null;
        item.currentStockQty = inventory.getQuantity() != null && inventory.getQuantity().getAvailableQty() != null
            ? inventory.getQuantity().getAvailableQty().intValue() : null;
        item.actualStockQty = item.currentStockQty;
        return item;
    }

    public FactoryMaterialReturnItem setProductionUseQty(Integer productionUseQty) {
        this.productionUseQty = productionUseQty;
        return this;
    }

    public FactoryMaterialReturnItem setRemainderQty(Integer remainderQty) {
        this.remainderQty = remainderQty;
        return this;
    }

    public FactoryMaterialReturnItem setActualStockQty(Integer actualStockQty) {
        this.actualStockQty = actualStockQty;
        return this;
    }

    public FactoryMaterialReturnItem setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void calculateRemainderRatio() {
        if (this.currentStockQty != null && this.currentStockQty > 0 && this.remainderQty != null) {
            this.remainderRatio = BigDecimal.valueOf(this.remainderQty)
                .divide(BigDecimal.valueOf(this.currentStockQty), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        } else {
            this.remainderRatio = null;
        }
    }
}
