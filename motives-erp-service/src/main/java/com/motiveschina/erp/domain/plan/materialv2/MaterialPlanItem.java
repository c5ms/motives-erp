package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "mrp_material_plan_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlanV2 plan;

    @Embedded
    private MaterialQuantity quantity = MaterialQuantity.empty();

    @Embedded
    private MaterialConfig config = MaterialConfig.empty();

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    public static MaterialPlanItem of(BigDecimal demandQty, MaterialConfig config) {
        var item = new MaterialPlanItem();
        item.quantity = MaterialQuantity.ofDemand(demandQty);
        item.config = config != null ? config : MaterialConfig.empty();
        return item;
    }

    public String key() {
        return String.valueOf(getSalesOrderItemId());
    }

    public MaterialPlanItem forSalesOrderItem(Long orderItemId) {
        this.salesOrderItemId = orderItemId;
        return this;
    }

    public MaterialPlanItem withMaterialCategory(MaterialCategory materialCategory) {
        this.materialCategory = materialCategory;
        return this;
    }

    public MaterialPlanItem withPlan(MaterialPlanV2 plan) {
        this.plan = plan;
        this.salesOrderId = plan.getSalesOrderId();
        return this;
    }

    public boolean isPendingAll() {
        return this.quantity.isPendingAll();
    }

    public boolean isActive() {
        return !this.quantity.isEmpty();
    }

    public void updateFrom(MaterialPlanItem newItem) {
        var newDemandQty = newItem.getQuantity().getDemandQty();
        var oldAcquired = this.quantity.getAcquiredQty();
        this.quantity = MaterialQuantity.ofDemand(newDemandQty).withAcquiredQty(oldAcquired);
        this.config = newItem.getConfig();
    }

    public void updateAcquired(BigDecimal acquired) {
        var acquiredQty = acquired != null ? acquired : BigDecimal.ZERO;
        this.quantity = this.quantity.withAcquiredQty(acquiredQty);
    }
}
