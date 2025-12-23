package com.motiveschina.erp.domain.plan.delivery;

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
@Table(name = "delivery_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryPlan extends AbstractDomainRoot {

    public static final ErrorCode CANNOT_DELETE_SCHEDULE = SimpleErrorCode.of("CANNOT_DELETE_SCHEDULE", "已签合同的出运计划不能删除");

    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    @Embedded
    private DeliveryQuantity quantity = DeliveryQuantity.empty();

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryPlanItem> items = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    @Column(name = "schedule_completed", nullable = false)
    private Boolean scheduleCompleted = false;

    @Column(name = "delivery_completed", nullable = false)
    private Boolean deliveryCompleted = false;

    public static DeliveryPlan create() {
        var plan = new DeliveryPlan();
        plan.scheduleCompleted = false;
        plan.deliveryCompleted = false;
        return plan;
    }

    public DeliveryPlan forSalesOrder(Customer customer, String styleNo, Long salesOrderId) {
        this.salesOrderId = salesOrderId;
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    public DeliveryPlan mergeItems(List<DeliveryPlanItem> newItems) {
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(DeliveryPlanItem::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(Collectors.toMap(DeliveryPlanItem::key, item -> item));

        var mergedItems = new ArrayList<DeliveryPlanItem>();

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
        this.items.forEach(item -> item.setPlan(this));
        this.tidyQty();
        return this;
    }

    public Optional<DeliveryPlanItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.getId() != null && item.getId().equals(itemId))
            .findFirst();
    }

    public void completeSchedule() {
        this.scheduleCompleted = true;
    }

    public DeliveryPlan pendingSchedule() {
        this.scheduleCompleted = false;
        return this;
    }

    public void completeDelivery() {
        this.deliveryCompleted = true;
    }

    public void pendingDelivery() {
        this.deliveryCompleted = false;
    }

    public void updateScheduleProgress(List<DeliverySchedule> schedules) {
        if (schedules == null) {
            schedules = List.of();
        }

        for (var item : this.items) {
            var shippedQty = schedules.stream()
                .flatMap(schedule -> schedule.getItems().stream())
                .filter(scheduleItem -> scheduleItem.getPlanItem() != null && scheduleItem.getPlanItem().getId().equals(item.getId()))
                .map(DeliveryScheduleItem::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            item.updateShipped(shippedQty);
        }

        this.tidyQty();
    }

    private void tidyQty() {
        var activeItems = this.items.stream()
            .filter(DeliveryPlanItem::isActive)
            .toList();

        if (CollectionUtils.isEmpty(activeItems)) {
            this.quantity = DeliveryQuantity.empty();
            return;
        }

        var demandQty = activeItems.stream()
            .map(DeliveryPlanItem::getQuantity)
            .map(DeliveryQuantity::getDemandQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var shippedQty = activeItems.stream()
            .map(DeliveryPlanItem::getQuantity)
            .map(DeliveryQuantity::getShippedQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        var pendingQty = activeItems.stream()
            .map(DeliveryPlanItem::getQuantity)
            .map(DeliveryQuantity::getPendingQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.quantity = DeliveryQuantity.of(demandQty, shippedQty, pendingQty);
    }

}

