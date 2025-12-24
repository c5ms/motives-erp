package com.motiveschina.erp.domain.plan.materialv2;

import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Entity
@Table(name = "mrp_material_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class MaterialPlanV2 extends AbstractDomainRoot {

    public static final ErrorCode CANNOT_DELETE_SCHEDULE = SimpleErrorCode.of("CANNOT_DELETE_SCHEDULE", "已签合同的满足计划不能删除");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    @Embedded
    private MaterialQuantity quantity = MaterialQuantity.empty();

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Column(name = "sales_order_material_id", nullable = false)
    private Long salesOrderMaterialId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "style_no")
    private String styleNo;

    @Column(name = "purchase_completed", nullable = false)
    private Boolean purchaseCompleted = false;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialPlanItem> items = new ArrayList<>();

    public static MaterialPlanV2 empty() {
        return new MaterialPlanV2();
    }

    public MaterialPlanV2 withMaterial(Material material){
        this.material = material;
        this.materialCategory = material != null ? material.getCategory() : null;
        return this;
    }

    public MaterialPlanV2 withSalesOrder(Long salesOrderId, Long salesOrderMaterialId, Customer customer, String styleNo) {
        this.salesOrderId = salesOrderId;
        this.salesOrderMaterialId = salesOrderMaterialId;
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    public MaterialPlanV2 mergeItems(List<MaterialPlanItem> newItems) {
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(MaterialPlanItem::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(Collectors.toMap(MaterialPlanItem::key, item -> item));

        var mergedItems = new ArrayList<MaterialPlanItem>();

        for (var entry : protectedItems.entrySet()) {
            var key = entry.getKey();
            var existingItem = entry.getValue();
            var newItem = newItemsMap.get(key);

            if (newItem != null) {
                existingItem.updateFrom(newItem);
            }
            mergedItems.add(existingItem);
        }

        for (var entry : newItemsMap.entrySet()) {
            if (!protectedItems.containsKey(entry.getKey())) {
                mergedItems.add(entry.getValue());
            }
        }

        this.items.clear();
        this.items.addAll(mergedItems);
        this.items.forEach(item -> {
            item.setPlan(this);
            item.setMaterialCategory(this.materialCategory);
        });
        this.tidyQty();
        return this;
    }

    public Optional<MaterialPlanItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.getId() != null && item.getId().equals(itemId))
            .findFirst();
    }

    public void updateScheduleProgress(List<MaterialSchedule> schedules) {
        if (schedules == null) {
            schedules = List.of();
        }

        for (var item : this.items) {
            var acquiredQty = schedules.stream()
                .flatMap(schedule -> schedule.getItems().stream())
                .filter(scheduleItem -> scheduleItem.getPlanItem() != null && scheduleItem.getPlanItem().getId().equals(item.getId()))
                .map(MaterialScheduleItem::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            item.updateAcquired(acquiredQty);
        }

        this.tidyQty();
    }

    private void tidyQty() {
        var activeItems = this.items.stream()
            .filter(MaterialPlanItem::isActive)
            .toList();

        if (CollectionUtils.isEmpty(activeItems)) {
            this.quantity = MaterialQuantity.empty();
            return;
        }

        var demandQty = activeItems.stream()
            .map(MaterialPlanItem::getQuantity)
            .map(MaterialQuantity::getDemandQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var acquiredQty = activeItems.stream()
            .map(MaterialPlanItem::getQuantity)
            .map(MaterialQuantity::getAcquiredQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var pendingQty = activeItems.stream()
            .map(MaterialPlanItem::getQuantity)
            .map(MaterialQuantity::getPendingQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = MaterialQuantity.of(demandQty, acquiredQty, pendingQty);
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.items) ;
    }

    public boolean isPendingAll() {
        return !this.quantity.hasAcquiredAny();
    }

    public void completePurchase() {
        this.purchaseCompleted = true;
    }

    public void pendingPurchase() {
        this.purchaseCompleted = false;
    }

}
