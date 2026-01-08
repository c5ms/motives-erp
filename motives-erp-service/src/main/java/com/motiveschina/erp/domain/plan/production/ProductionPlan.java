package com.motiveschina.erp.domain.plan.production;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


@Entity
@Table(name = "production_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionPlan extends AbstractDomainRoot {

    /**
     * 大货订单
     */
    @Column(name = "bulk_order_id", nullable = false)
    private Long bulkOrderId;

    /**
     * 汇总数量
     */
    @Embedded
    private ProductionQuantity quantity = ProductionQuantity.empty();

    /**
     * 生产需求列表
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionPlanItem> items = new ArrayList<>();

    /**
     * 客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * 款号
     */
    @Column(name = "style_no", nullable = false, length = 50)
    private String styleNo;

    /**
     * 是否排产完成
     */
    @Column(name = "schedule_completed")
    private Boolean scheduleCompleted = false;

    /**
     * 是否生产完成
     */
    @Column(name = "production_completed")
    private Boolean productionCompleted = false;

    /**
     * 总费用
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    public static ProductionPlan create() {
        var plan = new ProductionPlan();
        plan.scheduleCompleted = false;
        plan.productionCompleted = false;
        return plan;
    }

    public ProductionPlan forBulkOrder(Customer customer, String styleNo, Long bulkOrderId) {
        this.bulkOrderId = bulkOrderId;
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    public ProductionPlan mergeItems(List<ProductionPlanItem> newItems) {
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(ProductionPlanItem::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(Collectors.toMap(
                ProductionPlanItem::key,
                item -> item
            ));

        var mergedItems = new ArrayList<ProductionPlanItem>();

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

    public Optional<ProductionPlanItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.getId() != null && item.getId().equals(itemId))
            .findFirst();
    }

    public void completeSchedule() {
        this.scheduleCompleted = true;
    }

    public ProductionPlan pendingSchedule() {
        this.scheduleCompleted = false;
        return this;
    }

    public void completeProduction() {
        this.productionCompleted = true;
    }

    public void pendingProduction() {
        this.productionCompleted = false;
    }

    public void updateScheduleProgress(List<ProductionSchedule> schedules) {
        if (schedules == null) {
            schedules = List.of();
        }

        for (var item : this.items) {
            var scheduledQty = schedules.stream()
                .flatMap(schedule -> schedule.getItems().stream())
                .filter(scheduleItem -> scheduleItem.getPlanItem() != null && Objects.equals(scheduleItem.getPlanItem().getId(), item.getId()))
                .mapToInt(ProductionScheduleItem::getQuantity)
                .sum();
            item.updateScheduled(scheduledQty);
        }

        var totalAmount = schedules.stream()
            .map(ProductionSchedule::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = totalAmount.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

        this.tidyQty();
    }

    public void updateProductionProgress(List<ProductionReport> reports) {
        if (reports == null || reports.isEmpty()) {
            for (var item : this.items) {
                item.updateProduced(0);
            }
            this.tidyQty();
            return;
        }
        var totalOfflineQuantity = reports.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                report -> report.getSchedule().getId(),
                java.util.stream.Collectors.mapping(
                    report -> report.getOfflineQuantity() != null ? report.getOfflineQuantity() : 0,
                    java.util.stream.Collectors.collectingAndThen(
                        java.util.stream.Collectors.maxBy(Integer::compare),
                        opt -> opt.orElse(0)
                    )
                )
            ))
            .values()
            .stream()
            .mapToInt(Integer::intValue)
            .sum();
        if (this.items.isEmpty()) {
            this.tidyQty();
            return;
        }
        var totalDemand = this.items.stream()
            .mapToInt(item -> item.getQuantity().getDemand())
            .sum();
        if (totalDemand == 0) {
            for (var item : this.items) {
                item.updateProduced(0);
            }
            this.tidyQty();
            return;
        }
        var totalProduced = 0;
        var itemList = new ArrayList<>(this.items);
        for (int i = 0; i < itemList.size(); i++) {
            var planItem = itemList.get(i);
            var itemDemand = planItem.getQuantity().getDemand();
            int itemProduced;
            if (i == itemList.size() - 1) {
                itemProduced = totalOfflineQuantity - totalProduced;
            } else {
                itemProduced = totalDemand > 0 ? (int) Math.round((double) totalOfflineQuantity * itemDemand / totalDemand) : 0;
                totalProduced += itemProduced;
            }
            planItem.updateProduced(itemProduced);
        }
        this.tidyQty();
    }

    private void tidyQty() {
        var activeItems = this.items.stream()
            .filter(ProductionPlanItem::isActive)
            .toList();
        var demand = activeItems.stream()
            .map(ProductionPlanItem::getQuantity)
            .map(ProductionQuantity::getDemand)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var produced = activeItems.stream()
            .map(ProductionPlanItem::getQuantity)
            .map(ProductionQuantity::getProduced)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var scheduled = activeItems.stream()
            .map(ProductionPlanItem::getQuantity)
            .map(ProductionQuantity::getScheduled)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        this.quantity = ProductionQuantity.of(demand, scheduled, produced);
    }

}
