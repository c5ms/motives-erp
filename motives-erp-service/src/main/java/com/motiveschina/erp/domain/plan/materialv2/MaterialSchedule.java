package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterial;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "mrp_material_schedule")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MaterialPlanV2 plan;

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "schedule_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quantity = BigDecimal.ZERO;

    @OneToMany(mappedBy = "schedule", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialScheduleItem> items = new ArrayList<>();

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "unit_price", precision = 18, scale = 8)
    private BigDecimal unitPrice;

    @Column(name = "currency", length = 20)
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_material_id")
    private SupplierMaterial supplierMaterial;

    @Column(name = "item_level", nullable = false)
    private Boolean itemLevel = false;

    @Column(name = "supplier_material_color", length = 50)
    private String supplierMaterialColor;

    @Column(name = "supplier_material_size", length = 50)
    private String supplierMaterialSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "contract_id")
    private Long contractId;

    @Column(name = "contract_no", length = 50)
    private String contractNo;

    @Column(name = "contracted", nullable = false)
    private Boolean contracted = false;

    public static MaterialSchedule create(MaterialPlanV2 plan, Supplier supplier) {
        var schedule = new MaterialSchedule();
        schedule.plan = plan;
        schedule.salesOrderId = plan.getSalesOrderId();
        schedule.supplier = supplier;
        schedule.setItems(new ArrayList<>());
        return schedule;
    }

    public MaterialSchedule setItems(List<MaterialScheduleItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setSchedule(this));
        this.tidy();
        return this;
    }

    public Optional<MaterialScheduleItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> Objects.equals(item.getId(), itemId))
            .findFirst();
    }

    public MaterialScheduleItem createNewItem() {
        var item = new MaterialScheduleItem();
        item.setSchedule(this);
        this.items.add(item);
        return item;
    }

    public MaterialSchedule withPlan(MaterialPlanV2 plan) {
        this.plan = plan;
        this.salesOrderId = plan.getSalesOrderId();
        this.salesOrderMaterialId = plan.getSalesOrderMaterialId();
        this.materialCategory = plan != null ? plan.getMaterialCategory() : null;
        return this;
    }

    public MaterialSchedule withSupplier(Supplier supplier) {
        this.supplier = supplier;
        return this;
    }

    public MaterialSchedule withTimeLimitation(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public MaterialSchedule withUnitPrice(BigDecimal unitPrice, String currency) {
        this.unitPrice = unitPrice;
        this.currency = currency;
        this.tidy();
        return this;
    }

    public MaterialSchedule withSupplierMaterial(SupplierMaterial supplierMaterial) {
        this.supplierMaterial = supplierMaterial;
        return this;
    }

    public MaterialSchedule withItemLevel(Boolean itemLevel) {
        this.itemLevel = itemLevel != null ? itemLevel : false;
        return this;
    }

    public MaterialSchedule withSupplierMaterialColor(String supplierMaterialColor) {
        this.supplierMaterialColor = supplierMaterialColor;
        return this;
    }

    public MaterialSchedule withSupplierMaterialSize(String supplierMaterialSize) {
        this.supplierMaterialSize = supplierMaterialSize;
        return this;
    }

    public MaterialSchedule withMaterialCategory(MaterialCategory materialCategory) {
        this.materialCategory = materialCategory;
        return this;
    }

    public void signContract(Long contractId, String contractNo) {
        this.contractId = contractId;
        this.contractNo = contractNo;
        this.contracted = true;
    }

    public void releaseContract() {
        this.contractId = null;
        this.contractNo = null;
        this.contracted = false;
    }

    private void tidy() {
        this.quantity = this.items.stream()
            .map(MaterialScheduleItem::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var itemTotalAmount = this.items.stream()
            .filter(item -> item.getUnitPrice() != null && item.getQuantity() != null)
            .map(item -> item.getUnitPrice().multiply(item.getQuantity()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (itemTotalAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.totalAmount = itemTotalAmount.setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
            return;
        }

        if (this.unitPrice == null || this.quantity.compareTo(BigDecimal.ZERO) == 0) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }

        this.totalAmount = this.unitPrice.multiply(this.quantity)
            .setScale(DomainConstants.DECIMAL_SCALE, java.math.RoundingMode.HALF_UP);
    }

}
