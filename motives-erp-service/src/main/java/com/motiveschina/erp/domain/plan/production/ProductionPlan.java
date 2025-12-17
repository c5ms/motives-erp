package com.motiveschina.erp.domain.plan.production;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 主生产计划
 * <p>
 * 描述需要生产的生产任务集合，用于业务部门向生产部门申请排产。
 * 承载了业务到生产部门的连接作用，跟踪排产进度和生产进度。
 */
@Entity
@Table(name = "production_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionPlan extends AbstractDomainRoot {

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
    private List<ProductionRequirement> items = new ArrayList<>();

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
     * 计划类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private ProductionPlanType type = ProductionPlanType.SALES_ORDER;

    /**
     * 排产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "schedule_status", nullable = false, length = 50)
    private ProductionScheduleStatus scheduleStatus = ProductionScheduleStatus.PENDING;

    /**
     * 生产状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "production_status", nullable = false, length = 50)
    private ProductionPlanStatus productionStatus = ProductionPlanStatus.PENDING;

    /**
     * 合并新的生产需求
     *
     * @param newItems 新的生产需求列表
     */
    public void mergeItems(List<ProductionRequirement> newItems) {
        // todo 提取两个list 做 merge 的 公共方法
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(ProductionRequirement::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(java.util.stream.Collectors.toMap(
                ProductionRequirement::key,
                item -> item
            ));

        var mergedItems = new ArrayList<ProductionRequirement>();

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

    /**
     * 汇总所有明细项的数量信息
     */
    public void tidyQty() {
        var activeItems = this.items.stream()
            .filter(ProductionRequirement::isActive)
            .toList();
        var schedulePending = activeItems.stream()
            .map(ProductionRequirement::getProgress)
            .map(ProductionQuantity::getSchedulePending)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var scheduleActual = activeItems.stream()
            .map(ProductionRequirement::getProgress)
            .map(ProductionQuantity::getScheduleActual)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var productionPending = activeItems.stream()
            .map(ProductionRequirement::getProgress)
            .map(ProductionQuantity::getProductionPending)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var productionActual = activeItems.stream()
            .map(ProductionRequirement::getProgress)
            .map(ProductionQuantity::getProductionActual)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        this.quantity = ProductionQuantity.of(schedulePending, scheduleActual, productionPending, productionActual);
    }

    public static ProductionPlan empty() {
        var plan = new ProductionPlan();
        plan.scheduleStatus = ProductionScheduleStatus.PENDING;
        plan.productionStatus = ProductionPlanStatus.PENDING;
        return plan;
    }


    /**
     * 设置销售订单场景信息
     *
     * @param salesOrderId 销售订单
     * @return this
     */
    public ProductionPlan forSalesOrder(Customer customer, String styleNo, Long salesOrderId) {
        this.salesOrderId = salesOrderId;
        this.customer = customer;
        this.styleNo = styleNo;
        this.type = ProductionPlanType.SALES_ORDER;
        return this;
    }

    /**
     * 排产完成
     */
    public void completeSchedule() {
        this.scheduleStatus = ProductionScheduleStatus.COMPLETED;
        this.tidyQty();
    }

    /**
     * 生产完成
     */
    public void completeProduction() {
        this.productionStatus = ProductionPlanStatus.COMPLETED;
        this.tidyQty();
    }

    /**
     * 添加排产记录
     *
     * @param requirementId           生产需求ID
     * @param productionOrderId       加工单ID
     * @param productionOrderItemId   加工单项ID
     * @param productionOrderDetailId 加工明细ID
     * @param quantity                排产数量
     */
    public void addSchedule(Long requirementId, Long productionOrderId, Long productionOrderItemId, Long productionOrderDetailId, BigDecimal quantity) {
        var requirement = findRequirement(requirementId).orElse(null);
        if (requirement != null) {
            var schedule = ProductionSchedule.productionOrder(
                requirement,
                productionOrderId,
                productionOrderItemId,
                productionOrderDetailId,
                quantity
            );
            requirement.schedule(schedule);
            this.tidyQty();
        }
    }

    /**
     * 移除排产记录
     *
     * @param requirementId           生产需求ID
     * @param productionOrderId       加工单ID
     * @param productionOrderItemId   加工单项ID
     * @param productionOrderDetailId 加工明细ID
     */
    public void removeSchedule(Long requirementId, Long productionOrderId, Long productionOrderItemId, Long productionOrderDetailId) {
        var requirement = findRequirement(requirementId).orElse(null);
        if (requirement != null) {
            requirement.unschedule(productionOrderId, productionOrderItemId, productionOrderDetailId);
            this.tidyQty();
        }
    }

    /**
     * 查找生产需求
     *
     * @param requirementId 生产需求ID
     * @return 生产需求，如果不存在则返回 Optional.empty()
     */
    private Optional<ProductionRequirement> findRequirement(Long requirementId) {
        return this.items.stream()
            .filter(item -> item.getId().equals(requirementId))
            .findFirst();
    }

}
