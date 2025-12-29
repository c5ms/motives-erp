package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "material_schedule_item")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialScheduleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_item_id", nullable = false)
    private MaterialPlanItem planItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private MaterialSchedule schedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "supplier_material_color", length = 50)
    private String supplierMaterialColor;

    @Column(name = "supplier_material_size", length = 50)
    private String supplierMaterialSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "bulk_order_item_id", nullable = false)
    private Long bulkOrderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    public MaterialScheduleItem setSchedule(MaterialSchedule schedule) {
        this.schedule = schedule;
        this.bulkOrderId = schedule.getBulkOrderId();
        return this;
    }

    public MaterialScheduleItem setPlanItem(MaterialPlanItem planItem) {
        this.planItem = planItem;
        this.bulkOrderItemId = planItem.getBulkOrderItemId();
        this.bulkOrderId = planItem.getBulkOrderId();
        this.materialCategory = planItem.getMaterialCategory();
        this.customer = planItem.getCustomer();
        this.styleNo = planItem.getStyleNo();
        this.material = planItem.getMaterial();
        return this;
    }

    public MaterialScheduleItem setQuantity(BigDecimal quantity) {
        this.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        return this;
    }

    public MaterialScheduleItem setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }

    public MaterialScheduleItem setSupplierMaterialColor(String supplierMaterialColor) {
        this.supplierMaterialColor = supplierMaterialColor;
        return this;
    }

    public MaterialScheduleItem setSupplierMaterialSize(String supplierMaterialSize) {
        this.supplierMaterialSize = supplierMaterialSize;
        return this;
    }

}
