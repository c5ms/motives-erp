package com.motiveschina.erp.domain.plan.material;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.shared.utils.DomainUtils;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.Strings;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "material_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlan extends AbstractDomainRoot {

    public static final ErrorCode CANNOT_DELETE_SCHEDULE = SimpleErrorCode.of("CANNOT_DELETE_SCHEDULE", "已签合同的满足计划不能删除");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Embedded
    private MaterialPlanQuantity quantity = MaterialPlanQuantity.empty();

    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    @Column(name = "bulk_material_id", nullable = false)
    private Long bulkMaterialId;

    @Column(name = "material_color")
    private String materialColor;

    @Column(name = "material_size")
    private String materialSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "purchase_completed", nullable = false)
    private boolean purchaseCompleted = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MaterialPlanStatus status = MaterialPlanStatus.EFFECTIVE;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPlanItem> items = new ArrayList<>();

    public static MaterialPlan create(Material material, String materialColor, String materialSize) {
        var plan = new MaterialPlan();
        plan.material = material;
        plan.supplier = material.getSupplier();
        plan.materialColor = DomainUtils.normalizeColor(materialColor);
        plan.materialSize = DomainUtils.normalizeSize(materialSize);
        plan.tidy();
        return plan;
    }

    public MaterialPlan setBulkOrder(Long bulkOrderId, Long bulkMaterialId, Customer customer, String styleNo) {
        this.bulkOrderId = bulkOrderId;
        this.bulkMaterialId = bulkMaterialId;
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    public MaterialPlan setItems(List<MaterialPlanItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setPlan(this));
        this.tidy();
        return this;
    }

    public void updateQuantity(List<MaterialSchedule> schedules) {
        if (schedules == null) {
            this.quantity = this.quantity.withAcquiredQty(BigDecimal.ZERO);
            return;
        }

        var totalAcquiredQty = schedules.stream()
            .map(MaterialSchedule::getQuantity)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withAcquiredQty(totalAcquiredQty);
    }

    public void completePurchase() {
        this.purchaseCompleted = true;
    }

    public void pendingPurchase() {
        this.purchaseCompleted = false;
    }

    public boolean isEffective() {
        return this.status == MaterialPlanStatus.EFFECTIVE;
    }

    public boolean isEmpty() {
        return this.quantity.isEmpty() || CollectionUtils.isEmpty(this.items);
    }

    public boolean hasAcquiredAny() {
        return this.quantity.hasAcquiredAny();
    }

    public void clear() {
        this.items.clear();
        this.tidy();
    }

    private void tidy() {
        var activeItems = this.items.stream()
            .filter(MaterialPlanItem::isActive)
            .toList();

        var demandQty = activeItems.stream()
            .map(MaterialPlanItem::getDemandQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withDemandQty(demandQty);

        if (this.isEmpty()) {
            this.status = MaterialPlanStatus.INVALID;
        } else {
            this.status = MaterialPlanStatus.EFFECTIVE;
        }
    }

    public boolean isMatchColorAndSize(String materialColor, String materialSize) {
        return Strings.CI.equals(this.materialColor, DomainUtils.normalizeColor(materialColor))
               && Strings.CI.equals(this.materialSize, DomainUtils.normalizeSize(materialSize));
    }
}
