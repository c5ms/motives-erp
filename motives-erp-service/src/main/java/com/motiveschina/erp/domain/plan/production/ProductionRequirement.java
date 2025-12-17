package com.motiveschina.erp.domain.plan.production;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 生产需求
 * <p>
 * SKU级别的生产需求，每个需求对应一个SKU（款式-颜色-尺码+数量）。
 * 跟踪该需求的排产进度和生产进度。
 */
@Entity
@Table(name = "production_requirement")
@Getter
@Setter(AccessLevel.PROTECTED)
@FieldNameConstants
public class ProductionRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 主生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private ProductionPlan plan;

    /**
     * 需求类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ProductionRequirementType type;

    /**
     * 需求数量
     */
    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    /**
     * 进度跟踪
     */
    private ProductionQuantity progress = ProductionQuantity.empty();

    /**
     * 排产记录
     */
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionSchedule> schedules = new ArrayList<>();

    /**
     * 生产记录
     */
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionProgress> progresses = new ArrayList<>();

    /**
     * 订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;

    /**
     * 创建生产需求
     *
     * @param type     需求类型
     * @param quantity 需求数量
     */
    public static ProductionRequirement of(ProductionRequirementType type, Integer quantity) {
        var requirement = new ProductionRequirement();
        requirement.quantity = quantity;
        requirement.type = type;
        requirement.progress = ProductionQuantity.ofDemand(quantity);
        return requirement;
    }

    /**
     * 构建唯一键，用于匹配订单项
     *
     * @return 唯一键
     */
    public String key() {
        return String.format("%s", salesOrderItemId);
    }

    /**
     * 设置销售订单信息
     *
     * @param salesOrderItemId 订单明细ID
     * @return this
     */
    public ProductionRequirement forSalesOrder(Long salesOrderItemId) {
        this.salesOrderItemId = salesOrderItemId;
        return this;
    }

    /**
     * 排产
     *
     * @param schedule 排产记录
     */
    public void schedule(ProductionSchedule schedule) {
        schedule.setRequirement(this);
        this.schedules.add(schedule);

        var totalScheduled = this.schedules.stream()
            .map(ProductionSchedule::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .intValue();

        var demandQty = this.quantity;
        var newSchedulePending = demandQty - totalScheduled;
        if (newSchedulePending < 0) {
            newSchedulePending = 0;
        }

        var currentProductionActual = this.progress.getProductionActual();
        var newProductionPending = totalScheduled - currentProductionActual;
        if (newProductionPending < 0) {
            newProductionPending = 0;
        }

        this.progress = ProductionQuantity.of(
            newSchedulePending,
            totalScheduled,
            newProductionPending,
            currentProductionActual
        );
    }

    /**
     * 撤销排产
     *
     * @param productionOrderId       加工单ID
     * @param productionOrderItemId   加工单项ID
     * @param productionOrderDetailId 加工明细ID
     */
    public void unschedule(Long productionOrderId, Long productionOrderItemId, Long productionOrderDetailId) {
        this.schedules.removeIf(schedule ->
            schedule.getType() == ProductionScheduleType.PRODUCTION_ORDER
                && schedule.getProductionOrderId() != null && schedule.getProductionOrderId().equals(productionOrderId)
                && schedule.getProductionOrderItemId() != null && schedule.getProductionOrderItemId().equals(productionOrderItemId)
                && schedule.getProductionOrderDetailId() != null && schedule.getProductionOrderDetailId().equals(productionOrderDetailId)
        );

        var totalScheduled = this.schedules.stream()
            .map(ProductionSchedule::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .intValue();

        var demandQty = this.quantity;
        var newSchedulePending = demandQty - totalScheduled;
        if (newSchedulePending < 0) {
            newSchedulePending = 0;
        }

        var currentProductionActual = this.progress.getProductionActual();
        var newProductionPending = totalScheduled - currentProductionActual;
        if (newProductionPending < 0) {
            newProductionPending = 0;
        }

        this.progress = ProductionQuantity.of(
            newSchedulePending,
            totalScheduled,
            newProductionPending,
            currentProductionActual
        );
    }

    /**
     * 报工
     *
     * @param quantity   生产数量
     * @param reportDate 报工日期
     */
    public void report(BigDecimal quantity, LocalDate reportDate) {
        var progress = ProductionProgress.of(this, quantity, reportDate);
        this.progresses.add(progress);

        var totalProductionActual = this.progresses.stream()
            .map(ProductionProgress::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .intValue();

        var totalScheduleActual = this.progress.getScheduleActual();
        var newProductionPending = totalScheduleActual - totalProductionActual;
        if (newProductionPending < 0) {
            newProductionPending = 0;
        }

        this.progress = ProductionQuantity.of(
            this.progress.getSchedulePending(),
            totalScheduleActual,
            newProductionPending,
            totalProductionActual
        );
    }

    /**
     * 判断是否完全没有排产和生产
     *
     * @return true 如果完全没有排产和生产
     */
    public boolean isPendingAll() {
        return this.progress.getScheduleActual() == 0 && this.progress.getProductionActual() == 0;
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
    public void updateFrom(ProductionRequirement newRequirement) {
        var newQuantity = newRequirement.getQuantity();
        this.quantity = newQuantity;

        var oldScheduleActual = this.progress.getScheduleActual();
        var oldProductionActual = this.progress.getProductionActual();

        var newSchedulePending = newQuantity - oldScheduleActual;
        if (newSchedulePending < 0) {
            newSchedulePending = 0;
        }

        var newProductionPending = oldScheduleActual - oldProductionActual;
        if (newProductionPending < 0) {
            newProductionPending = 0;
        }

        this.progress = ProductionQuantity.of(
            newSchedulePending,
            oldScheduleActual,
            newProductionPending,
            oldProductionActual
        );
    }

}
