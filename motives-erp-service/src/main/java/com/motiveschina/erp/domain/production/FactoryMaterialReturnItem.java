package com.motiveschina.erp.domain.production;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.inventory.Inventory;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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

    @Column(name = "current_stock_qty",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal currentStockQty;

    @Column(name = "production_use_qty",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionUseQty;

    @Column(name = "remainder_qty",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal remainderQty;

    @Column(name = "actual_stock_qty",  precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualStockQty;

    @Column(name = "remainder_ratio", precision = 10, scale = 2)
    private BigDecimal remainderRatio;

    @Column(name = "remark", length = 500)
    private String remark;

    public static FactoryMaterialReturnItem create(FactoryMaterialReturn factoryMaterialReturn, Inventory inventory, BigDecimal productionUseQty) {
        var item = new FactoryMaterialReturnItem();
        item.factoryMaterialReturn = factoryMaterialReturn;
        item.inventoryId = inventory.getId();
        item.material = inventory.getUnit() != null ? inventory.getUnit().getMaterial() : null;
        item.supplier = inventory.getUnit() != null ? inventory.getUnit().getSupplier() : null;
        item.bulkOrderId = inventory.getCtx() != null ? inventory.getCtx().getBulkOrderId() : null;
        item.currentStockQty = inventory.getQuantity() != null && inventory.getQuantity().getAvailableQty() != null
            ? inventory.getQuantity().getAvailableQty() : null;
        item.productionUseQty = productionUseQty;
        item.actualStockQty = item.currentStockQty;
        item.calculateRemainderQty();
        return item;
    }

    public FactoryMaterialReturnItem setProductionUseQty(BigDecimal productionUseQty) {
        this.productionUseQty = productionUseQty;
        return this;
    }

    public FactoryMaterialReturnItem setRemainderQty(BigDecimal remainderQty) {
        this.remainderQty = remainderQty;
        return this;
    }

    public FactoryMaterialReturnItem setActualStockQty(BigDecimal actualStockQty) {
        this.actualStockQty = actualStockQty;
        return this;
    }

    private void calculateRemainderQty() {
        if (this.currentStockQty != null && this.productionUseQty != null) {
            this.remainderQty = this.currentStockQty.subtract(this.productionUseQty);
        } else {
            this.remainderQty = null;
        }
        this.calculateRemainderRatio();
    }

    public FactoryMaterialReturnItem setRemark(String remark) {
        this.remark = remark;
        return this;
    }

    public void calculateRemainderRatio() {
        if (this.currentStockQty != null && this.currentStockQty.compareTo(BigDecimal.ZERO) > 0 && this.remainderQty != null) {
            this.remainderRatio = this.remainderQty
                .divide(this.currentStockQty, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        } else {
            this.remainderRatio = null;
        }
    }
}
