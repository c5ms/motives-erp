package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseSchedule;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseScheduleStatus;
import com.motiveschina.erp.domain.material.transfer.MaterialTransfer;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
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
@Table(name = "material_request")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequest extends AbstractDomainRoot {
    /**
     * 物料采购计划最小完成百分比（97% = 100% - 3%）
     * 用于：判断物料采购计划是否可以标记为完成状态
     */
    public static final BigDecimal MATERIAL_PLAN_MIN_COMPLETION_PERCENTAGE = new BigDecimal("97");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Embedded
    @NonNull
    private MaterialRequestQuantity quantity = MaterialRequestQuantity.empty();

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

    @Column(name = "bulk_bom_id")
    private Long bulkBomId;

    @Column(name = "bulk_material_id")
    private Long bulkMaterialId;

    @Column(name = "purchase_order_id")
    private Long purchaseOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRequestStatus status = MaterialRequestStatus.EFFECTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", length = 20)
    private MaterialRequestPurpose purpose;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequestItem> items = new ArrayList<>();

    @Column(name = "is_completable", columnDefinition = "boolean default false")
    private Boolean isCompletable = false;

    @Column(name = "is_completed", columnDefinition = "boolean default false")
    private Boolean isCompleted = false;

    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    public static MaterialRequest create(Material material) {
        var request = new MaterialRequest();
        request.material = material;
        request.supplier = material.getSupplier();
        request.isCustomerSpecified = Boolean.TRUE.equals(material.getIsCustomerSpecified());
        request.tidy();
        return request;
    }

    public MaterialRequest forBulkOrder(Long bulkOrderId, Long bulkBomId, Long bulkMaterialId) {
        this.bulkOrderId = bulkOrderId;
        this.bulkMaterialId = bulkMaterialId;
        this.bulkBomId = bulkBomId;
        this.purpose = MaterialRequestPurpose.PURCHASE_FOR_BULK;
        return this;
    }

    public MaterialRequest forPurchaseOrder(Long purchaseOrderId, MaterialRequestPurpose purpose) {
        this.purchaseOrderId = purchaseOrderId;
        this.purpose = purpose;
        return this;
    }


    public MaterialRequest setItems(List<MaterialRequestItem> items) {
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
        return this.status == MaterialRequestStatus.EFFECTIVE;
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
            .filter(MaterialRequestItem::isActive)
            .toList();

        var demandQty = activeItems.stream()
            .map(MaterialRequestItem::getDemandQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withDemandQty(demandQty);

        if (this.isEmpty()) {
            this.status = MaterialRequestStatus.INVALID;
        } else {
            this.status = MaterialRequestStatus.EFFECTIVE;
        }
    }


    /**
     * 批量更新采购数量
     *
     * @param purchaseSchedules 已经安排所有物料采购
     */
    public void updateQuantity(List<MaterialPurchaseSchedule> purchaseSchedules) {
        if (purchaseSchedules == null || purchaseSchedules.isEmpty()) {
            this.quantity = this.quantity.withPurchaseQty(BigDecimal.ZERO, this.quantity.getTransferQty());
            this.isCompletable = false;
            return;
        }

        var totalPurchaseQty = purchaseSchedules.stream()
            .map(MaterialPurchaseSchedule::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withPurchaseQty(totalPurchaseQty, this.quantity.getTransferQty());

        this.isCompletable = purchaseSchedules.stream().allMatch(purchaseSchedule -> purchaseSchedule.getStatus() == MaterialPurchaseScheduleStatus.CONTRACT_EFFECTIVE);
    }

    /**
     * 更新调拨数量
     *
     * @param transfers 已经安排的所有物料调拨
     */
    public void updateTransferQuantity(List<MaterialTransfer> transfers) {
        if (transfers == null || transfers.isEmpty()) {
            this.quantity = this.quantity.withPurchaseQty(this.quantity.getPurchaseQty(), BigDecimal.ZERO);
            this.isCompletable = false;
            return;
        }

        var totalTransferQty = transfers.stream()
            .map(MaterialTransfer::getEffectiveQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = this.quantity.withPurchaseQty(this.quantity.getPurchaseQty(), totalTransferQty);
        // todo 部考虑使用数量决定是否可完成
        this.isCompletable = this.quantity.getObtainedPercentage().compareTo(MATERIAL_PLAN_MIN_COMPLETION_PERCENTAGE) >= 0;
    }

}
