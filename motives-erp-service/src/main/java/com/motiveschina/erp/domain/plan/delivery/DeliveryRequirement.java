package com.motiveschina.erp.domain.plan.delivery;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 出货需求
 * <p>
 * SKU级别的出货需求，每个需求对应一个SKU（款式-颜色-尺码+数量）。
 * 跟踪该需求的出货进度。
 */
@Entity
@Table(name = "delivery_requirement")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class DeliveryRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 出货计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DeliveryPlan plan;

    /**
     * 需求类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private DeliveryRequirementType type;

    /**
     * 需求数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 进度跟踪
     */
    private DeliveryQuantity progress = DeliveryQuantity.empty();

    /**
     * 出货记录
     */
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DeliveryRecord> records = new ArrayList<>();

    /**
     * 订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long orderItemId;

    /**
     * 创建出货需求
     *
     * @param type     需求类型
     * @param quantity 需求数量
     */
    public static DeliveryRequirement of(DeliveryRequirementType type, Integer quantity) {
        var requirement = new DeliveryRequirement();
        requirement.quantity = quantity;
        requirement.type = type;
        requirement.progress = DeliveryQuantity.ofDemand(quantity);
        return requirement;
    }

    /**
     * 构建唯一键，用于匹配订单项
     *
     * @return 唯一键
     */
    public String key() {
        return String.format("%s", getOrderItemId());
    }

    /**
     * 设置销售订单信息
     *
     * @param orderItemId 订单明细ID
     * @return this
     */
    public DeliveryRequirement forSalesOrder(Long orderItemId) {
        this.orderItemId = orderItemId;
        return this;
    }

    /**
     * 出货
     *
     * @param quantity   出货数量
     */
    public void schedule(BigDecimal quantity) {
        var record = DeliveryRecord.of(this, quantity);
        this.records.add(record);

        var totalScheduled = this.records.stream()
            .map(DeliveryRecord::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .intValue();

        var demandQty = this.quantity;
        var newDeliveryPending = demandQty - totalScheduled;
        if (newDeliveryPending < 0) {
            newDeliveryPending = 0;
        }

        this.progress = DeliveryQuantity.of(
            newDeliveryPending,
            totalScheduled
        );
    }

    /**
     * 判断是否完全没有出货
     *
     * @return true 如果完全没有出货
     */
    public boolean isPendingAll() {
        return this.progress.getDeliveryActual() == 0;
    }

    /**
     * 判断是否活跃（数量大于0）
     *
     * @return true 如果活跃
     */
    public boolean isActive() {
        return this.quantity > 0;
    }

    /**
     * 从新的需求更新需求数量
     *
     * @param newRequirement 新的需求
     */
    public void updateFrom(DeliveryRequirement newRequirement) {
        var newQuantity = newRequirement.getQuantity();
        this.quantity = newQuantity;

        var oldDeliveryActual = this.progress.getDeliveryActual();

        var newDeliveryPending = newQuantity - oldDeliveryActual;
        if (newDeliveryPending < 0) {
            newDeliveryPending = 0;
        }

        this.progress = DeliveryQuantity.of(
            newDeliveryPending,
            oldDeliveryActual
        );
    }

}
