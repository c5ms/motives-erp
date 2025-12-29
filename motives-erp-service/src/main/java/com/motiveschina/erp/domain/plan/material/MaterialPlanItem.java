package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_plan_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlanItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlan plan;

    @Embedded
    private MaterialPlanQuantity quantity = MaterialPlanQuantity.empty();

    @Embedded
    private MaterialConfig config = MaterialConfig.empty();

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "bulk_order_item_id", nullable = false)
    private Long bulkOrderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    public static MaterialPlanItem of(Material material, MaterialConfig config, BigDecimal demandQty) {
        var item = new MaterialPlanItem();
        item.material = material;
        item.materialCategory = material.getCategory();
        item.quantity = MaterialPlanQuantity.ofDemand(demandQty);
        item.config = config != null ? config : MaterialConfig.empty();
        return item;
    }

    protected void setPlan(MaterialPlan plan) {
        this.plan = plan;
        this.bulkOrderId = plan.getBulkOrderId();
        this.customer = plan.getCustomer();
        this.styleNo = plan.getStyleNo();
    }

    public MaterialPlanItem withBulkOrderItemId(Long orderItemId) {
        this.bulkOrderItemId = orderItemId;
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
        this.quantity = MaterialPlanQuantity.ofDemand(newDemandQty).withAcquiredQty(oldAcquired);
        this.config = newItem.getConfig();
    }

    public void updateAcquired(BigDecimal acquired) {
        var acquiredQty = acquired != null ? acquired : BigDecimal.ZERO;
        this.quantity = this.quantity.withAcquiredQty(acquiredQty);
    }
}
