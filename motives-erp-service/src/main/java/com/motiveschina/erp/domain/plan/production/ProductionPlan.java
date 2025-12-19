package com.motiveschina.erp.domain.plan.production;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
    public static final ErrorCode CANNOT_DELETE_SCHEDULE = SimpleErrorCode.of("CANNOT_DELETE_SCHEDULE", "已签合同的排产记录不能删除");

    /**
     * 销售订单
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long salesOrderId;

    /**
     * 汇总数量
     */
    private ProductionQuantity quantity = ProductionQuantity.empty();

    /**
     * 生产需求列表
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionPlanItem> items = new ArrayList<>();

    /**
     * 排产记录列表
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionSchedule> schedules = new ArrayList<>();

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
    private Boolean scheduleCompleted = false;

    /**
     * 是否生产完成
     */
    private Boolean productionCompleted = false;

    /**
     * 总费用
     */
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    public static ProductionPlan empty() {
        var plan = new ProductionPlan();
        plan.scheduleCompleted = false;
        plan.productionCompleted = false;
        return plan;
    }

    public ProductionPlan forSalesOrder(Customer customer, String styleNo, Long salesOrderId) {
        this.salesOrderId = salesOrderId;
        this.customer = customer;
        this.styleNo = styleNo;
        return this;
    }

    // todo  优化排产计划更新功能
    public void mergeItems(List<ProductionPlanItem> newItems) {
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(ProductionPlanItem::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(java.util.stream.Collectors.toMap(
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
    }

    private void tidyQty() {
        var effectiveSchedules = this.schedules;

        for (var item : this.items) {
            var scheduledQty = effectiveSchedules.stream()
                .flatMap(schedule -> schedule.getItems().stream())
                .filter(scheduleItem -> scheduleItem.getPlanItem() != null && scheduleItem.getPlanItem().equals(item))
                .mapToInt(ProductionScheduleItem::getQuantity)
                .sum();
            item.updateScheduled(scheduledQty);
        }

        var activeItems = this.items.stream()
            .filter(ProductionPlanItem::isActive)
            .toList();
        var demand = activeItems.stream()
            .map(ProductionPlanItem::getQuantity)
            .map(ProductionQuantity::getDemand)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var scheduled = effectiveSchedules.stream()
            .mapToInt(ProductionSchedule::getQuantity)
            .sum();
        this.quantity = this.quantity.withScheduled(scheduled).withDemand(demand);

        var totalAmount = effectiveSchedules.stream()
            .map(ProductionSchedule::getTotalAmount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = totalAmount.setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    public Optional<ProductionPlanItem> findItem(Long itemId) {
        return this.items.stream()
            .filter(item -> item.getId() != null && item.getId().equals(itemId))
            .findFirst();
    }

    public Optional<ProductionSchedule> findSchedule(Long scheduleId) {
        if (scheduleId == null) {
            return Optional.empty();
        }
        return this.schedules.stream()
            .filter(schedule -> schedule.getId() != null && schedule.getId().equals(scheduleId))
            .findFirst();
    }

    public void putSchedule(ProductionSchedule schedule) {
        schedule.withPlan(this);
        if (schedule.getId() == null) {
            this.schedules.add(schedule);
        } else {
            this.schedules.removeIf(s -> Objects.equals(s.getId(), schedule.getId()));
            this.schedules.add(schedule);
        }
        this.tidyQty();
    }

    public void removeSchedule(ProductionSchedule schedule) {
        AssertionUtils.must(!schedule.getContracted(), CANNOT_DELETE_SCHEDULE);
        this.schedules.removeIf(s -> Objects.equals(s.getId(), schedule.getId()));
        this.tidyQty();
    }

    public void completeSchedule() {
        this.scheduleCompleted = true;
    }

    public void pendingSchedule() {
        this.scheduleCompleted = false;
    }

    public void completeProduction() {
        this.productionCompleted = true;
    }

    public void pendingProduction() {
        this.productionCompleted = false;
    }

}
