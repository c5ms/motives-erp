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
public class ProductionPlanItem {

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
    private ProductionPlanItemType type;

    /**
     * 进度跟踪
     */
    private ProductionQuantity quantity = ProductionQuantity.empty();

    /**
     * 排产记录
     */
    @OneToMany(mappedBy = "requirement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductionSchedule> schedules = new ArrayList<>();

    /**
     * 订单明细ID
     */
    @Column(name = "sales_order_item_id", nullable = false)
    private Long salesOrderItemId;


}
