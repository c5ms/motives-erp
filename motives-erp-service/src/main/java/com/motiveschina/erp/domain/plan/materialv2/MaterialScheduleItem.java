package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Entity
@Table(name = "mrp_material_schedule_item")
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
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal unitPrice;

    @Column(name = "supplier_material_color", length = 50)
    private String supplierMaterialColor;

    @Column(name = "supplier_material_size", length = 50)
    private String supplierMaterialSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;


    public String key() {
        return String.join("-", new String[]{
            String.valueOf(this.getSalesOrderId()),
            String.valueOf(this.supplierMaterial.getId()),
            this.supplierMaterialColor != null ? this.supplierMaterialColor : "",
            this.supplierMaterialSize != null ? this.supplierMaterialSize : "",
            String.valueOf(this.unitPrice)
        });
    }


    public MaterialScheduleItem forPlanItem(MaterialPlanItem planItem) {
        this.planItem = planItem;
        this.salesOrderItemId = planItem.getSalesOrderItemId();
        this.salesOrderId = planItem.getSalesOrderId();
        return this;
    }

    public MaterialScheduleItem withQuantity(BigDecimal quantity) {
        this.quantity = quantity != null ? quantity : BigDecimal.ZERO;
        return this;
    }

    public MaterialScheduleItem withSupplierMaterial(SupplierMaterial supplierMaterial) {
        this.supplierMaterial = supplierMaterial;
        return this;
    }

    public MaterialScheduleItem withUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }

    public MaterialScheduleItem withSupplierMaterialColor(String supplierMaterialColor) {
        this.supplierMaterialColor = supplierMaterialColor;
        return this;
    }

    public MaterialScheduleItem withSupplierMaterialSize(String supplierMaterialSize) {
        this.supplierMaterialSize = supplierMaterialSize;
        return this;
    }

    public MaterialScheduleItem withMaterialCategory(MaterialCategory materialCategory) {
        this.materialCategory = materialCategory;
        return this;
    }

}
