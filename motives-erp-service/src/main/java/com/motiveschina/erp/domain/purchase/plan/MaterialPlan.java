package com.motiveschina.erp.domain.purchase.plan;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.lang.NonNull;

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
    /**
     * 物料计划最小完成百分比（97% = 100% - 3%）
     * 用于：判断物料计划是否可以标记为完成状态
     */
    public static final BigDecimal MATERIAL_PLAN_MIN_COMPLETION_PERCENTAGE = new BigDecimal("97");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Embedded
    @NonNull
    private MaterialPlanQuantity quantity = MaterialPlanQuantity.empty();

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_bom_id")
    private Long bulkBomId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "preparation_id")
    private Long preparationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",  length = 20)
    private MaterialPlanStatus status = MaterialPlanStatus.EFFECTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose",  length = 20)
    private MaterialPlanPurpose purpose;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPlanItem> items = new ArrayList<>();

    @Column(name = "is_completable",  columnDefinition = "boolean default false")
    private boolean completable = false;

    @Column(name = "is_completed",  columnDefinition = "boolean default false")
    private boolean isCompleted = false;

    public static MaterialPlan create(Material material) {
        var plan = new MaterialPlan();
        plan.material = material;
        plan.supplier = material.getSupplier();
        plan.tidy();
        return plan;
    }

    public MaterialPlan forBulkOrder(Long bulkOrderId, Long bulkBomId, Long bulkMaterialId) {
        this.bulkOrderId = bulkOrderId;
        this.bulkMaterialId = bulkMaterialId;
        this.bulkBomId=bulkBomId;
        this.purpose = MaterialPlanPurpose.PURCHASE_FOR_BULK;
        return this;
    }

    public MaterialPlan forMaterialPreparation(Long preparationId, MaterialPlanPurpose purpose) {
        this.preparationId = preparationId;
        this.purpose = purpose;
        return this;
    }

    public MaterialPlan setCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }

    public MaterialPlan setStyle(String styleNo) {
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

    public void completePurchase() {
        this.isCompleted = true;
    }

    public void pendingPurchase() {
        this.isCompleted = false;
    }

    public boolean isEffective() {
        return this.status == MaterialPlanStatus.EFFECTIVE;
    }

    public boolean isEmpty() {
        return this.quantity.isEmpty() || CollectionUtils.isEmpty(this.items);
    }

    public boolean hasPurchaseAny() {
        return this.quantity.hasPurchaseAny();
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

    /**
     * 当前 MaterialSchedule 只对 withPurchaseQty 负责
     *
     * @param schedules 已经安排的所有物料编排
     */
    public void updateQuantity(List<MaterialSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            this.quantity = this.quantity.withPurchaseQty(BigDecimal.ZERO, this.quantity.getTransferQty());
            this.completable = false;
            return;
        }

        var totalPurchaseQty = schedules.stream()
            .map(MaterialSchedule::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withPurchaseQty(totalPurchaseQty, this.quantity.getTransferQty());

        var allContractsSigned = schedules.stream()
            .allMatch(schedule -> schedule.getStatus() == MaterialScheduleStatus.CONTRACT_EFFECTIVE);
        this.completable = this.quantity.getObtainedPercentage().compareTo(MATERIAL_PLAN_MIN_COMPLETION_PERCENTAGE) >= 0
            && allContractsSigned;
    }

    /**
     * 更新调拨数量
     *
     * @param transfers 已经安排的所有物料调拨
     */
    public void updateTransferQuantity(List<MaterialTransfer> transfers) {
        if (transfers == null || transfers.isEmpty()) {
            this.quantity = this.quantity.withPurchaseQty(this.quantity.getPurchaseQty(), BigDecimal.ZERO);
            this.completable = false;
            return;
        }

        var totalTransferQty = transfers.stream()
            .map(MaterialTransfer::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withPurchaseQty(this.quantity.getPurchaseQty(), totalTransferQty);

        this.completable = this.quantity.getObtainedPercentage().compareTo(MATERIAL_PLAN_MIN_COMPLETION_PERCENTAGE) >= 0;
    }

}
