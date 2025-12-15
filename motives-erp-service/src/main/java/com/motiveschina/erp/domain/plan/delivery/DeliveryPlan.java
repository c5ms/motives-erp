package com.motiveschina.erp.domain.plan.delivery;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 出货计划
 * <p>
 * 描述需要出货的出货任务集合，用于业务部门向物流部门申请出货。
 * 承载了业务到物流部门的连接作用，跟踪出货进度。
 */
@Entity
@Table(name = "delivery_plan")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryPlan extends AbstractDomainRoot {

    /**
     * 销售订单
     */
    @Column(name = "sales_order_id", nullable = false)
    private Long orderId;

    /**
     * 汇总数量
     */
    private DeliveryQuantity quantity = DeliveryQuantity.empty();

    /**
     * 出货需求列表
     */
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryRequirement> items = new ArrayList<>();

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
    private DeliveryPlanType type = DeliveryPlanType.SALES_ORDER;

    /**
     * 计划状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private DeliveryPlanStatus status = DeliveryPlanStatus.PENDING;

    /**
     * 合并新的出货需求
     *
     * @param newItems 新的出货需求列表
     */
    public void mergeItems(List<DeliveryRequirement> newItems) {
        var protectedItems = this.items.stream()
            .filter(item -> !item.isPendingAll())
            .collect(Collectors.toMap(DeliveryRequirement::key, item -> item));

        var newItemsMap = newItems.stream()
            .collect(java.util.stream.Collectors.toMap(
                DeliveryRequirement::key,
                item -> item
            ));

        var mergedItems = new ArrayList<DeliveryRequirement>();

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
            .filter(DeliveryRequirement::isActive)
            .toList();
        var deliveryPending = activeItems.stream()
            .map(DeliveryRequirement::getProgress)
            .map(DeliveryQuantity::getDeliveryPending)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        var deliveryActual = activeItems.stream()
            .map(DeliveryRequirement::getProgress)
            .map(DeliveryQuantity::getDeliveryActual)
            .mapToInt(NumberUtil::nullToZero)
            .sum();
        this.quantity = DeliveryQuantity.of(deliveryPending, deliveryActual);
    }

    public static DeliveryPlan empty() {
        var plan = new DeliveryPlan();
        plan.status = DeliveryPlanStatus.PENDING;
        return plan;
    }


    /**
     * 设置销售订单场景信息
     *
     * @param orderId 销售订单
     * @return this
     */
    public DeliveryPlan forSalesOrder(Customer customer, String styleNo, Long orderId) {
        this.orderId = orderId;
        this.customer = customer;
        this.styleNo = styleNo;
        this.type = DeliveryPlanType.SALES_ORDER;
        return this;
    }

    /**
     * 出运完成
     */
    public void completeDelivery() {
        this.status = DeliveryPlanStatus.COMPLETED;
        this.tidyQty();
    }

}
