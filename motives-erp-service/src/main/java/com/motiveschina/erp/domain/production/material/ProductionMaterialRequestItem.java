package com.motiveschina.erp.domain.production.material;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItem;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleItem;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "production_material_request_item")
@Getter
@Setter
@Accessors(chain = true)
@FieldNameConstants
public class ProductionMaterialRequestItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private ProductionMaterialRequest productionMaterialRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    @Column(name = "purchase_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseDemandQty = BigDecimal.ZERO;

    @Column(name = "production_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionConsumption;

    @Column(name = "purchase_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseConsumption;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_item_id")
    private ProductionScheduleItem productionScheduleItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_item_id")
    private BulkOrderItem bulkOrderItem;

    public static ProductionMaterialRequestItem create(
            Material material,
            BigDecimal demandQty,
            BigDecimal productionConsumption,
            BigDecimal purchaseDemandQty,
            BigDecimal purchaseConsumption) {
        var item = new ProductionMaterialRequestItem();
        item.material = material;
        item.supplier = material.getSupplier();
        item.demandQty = demandQty != null && demandQty.compareTo(BigDecimal.ZERO) > 0 ? demandQty : BigDecimal.ZERO;
        item.productionConsumption = productionConsumption;
        item.purchaseDemandQty = purchaseDemandQty != null && purchaseDemandQty.compareTo(BigDecimal.ZERO) > 0 ? purchaseDemandQty : BigDecimal.ZERO;
        item.purchaseConsumption = purchaseConsumption;
        return item;
    }

    public boolean isActive() {
        return this.demandQty != null && this.demandQty.compareTo(BigDecimal.ZERO) > 0;
    }

    public String groupKey() {
        return this.material.getId() + ":" + (this.supplier != null ? this.supplier.getId() : "null");
    }
}
