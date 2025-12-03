package com.motiveschina.erp.domain.order;

import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialSizeListConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "sales_order_material")
@Getter
@Setter
public class SalesOrderMaterial extends AbstractDomainRoot {

    public static final ErrorCode INVALID_STATUS = SimpleErrorCode.of("INVALID_STATUS", "无效的状态");

    /**
     * 类型 面料、辅料
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private MaterialCategory category;

    /**
     * 订单执行计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "execution_id", nullable = false)
    private SalesOrderExecution execution;

    /**
     * 部位
     */
    @Column(name = "part")
    private String part;

    /**
     * 物料名称
     */
    @Column(name = "material_id")
    private Long materialId;

    /**
     * 物料分类
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

    /**
     * 规格说明
     */
    @Column(name = "specification", length = 200)
    private String specification;

    /**
     * 成分
     */
    @Column(name = "composition", length = 100)
    private String composition;

    /**
     * 幅宽(m)
     */
    @Column(name = "width")
    private String width;

    /**
     * 克重g/m²
     */
    @Column(name = "gram_weight")
    private BigDecimal gramWeight;

    /**
     * 单位
     */
    @Column(name = "unit", length = 20)
    private String unit;

    /**
     * po订单号(指定某一个物料仅此订单使用)
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * 预算单价  -预留字段
     */
    @Column(name = "budget_price", precision = 5, scale = 2)
    private BigDecimal budgetPrice;

    /**
     * 是否超预算 -预留字段
     */
    @Column(name = "is_over_budget")
    private boolean isOverBudget;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 用量（如果是分用量,此值无效）
     */
    @Column(name = "consumption", precision = 5, scale = 2)
    private BigDecimal consumption;

    /**
     * 是否分色
     */
    @Column(name = "is_color_separated")
    private boolean isColorSeparated = false;

    /**
     * 是否分码
     */
    @Column(name = "is_size_separated")
    private boolean isSizeSeparated = false;

    /**
     * 是否分用量
     */
    @Column(name = "is_consumption_separated")
    private boolean isConsumptionSeparated = false;

    /**
     * 损耗(%)
     */
    @Column(name = "loss_rate", precision = 5, scale = 2)
    private BigDecimal lossRate;

    /**
     * 需求数量
     */
    @Column(name = "demand_qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal demandQty = BigDecimal.valueOf(0);

    /**
     * 已获取数量
     */
    @Column(name = "acquired_qty", nullable = false, precision = 22, scale = 4)
    private BigDecimal acquiredQty = BigDecimal.valueOf(0);

    /**
     * 是否满足需求
     */
    private boolean isCompleted = false;

    /**
     * 排序
     */
    @Column(name = "sort_num")
    private Integer sortNum;

    /**
     * 统配颜色
     */
    @Column(name = "color", length = 50)
    private String color;

    /**
     * 统配尺码
     */
    @Column(name = "size", length = 50)
    private String size;

    /**
     * 物料分色明细
     */
    @Convert(converter = SalesOrderMaterialColorListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<SalesOrderMaterialColor> colors = Lists.newArrayList();

    /**
     * 物料分码明细
     */
    @Convert(converter = SalesOrderMaterialSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<SalesOrderMaterialSize> sizes = Lists.newArrayList();

    /**
     * 物料分码分量明细
     */
    @Convert(converter = SalesOrderMaterialConsumptionListConverter.class)
    @Column(name = "consumptions", columnDefinition = "JSON")
    private List<SalesOrderMaterialConsumption> consumptions = Lists.newArrayList();


    /**
     * 采购进展
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "progress", length = 50)
    private SalesOrderMaterialProgress progress = SalesOrderMaterialProgress.UNPLACED_PURCHASE;

    /**
     * 采购类型 (采购、客供、工厂采购)
     */
    @Column(name = "purchase_type", length = 50)
    private SalesOrderMaterialAcquireType acquireType = SalesOrderMaterialAcquireType.SELF_PURCHASE;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private SalesOrderMaterialStatus status = SalesOrderMaterialStatus.DRAFT;

    public void submit() {
        AssertionUtils.mustNot(this.status == SalesOrderMaterialStatus.SUBMITTED, INVALID_STATUS);
        this.status = SalesOrderMaterialStatus.SUBMITTED;
    }

    /**
     * 撤销物料
     */
    public void revoke() {
        AssertionUtils.must(this.status == SalesOrderMaterialStatus.SUBMITTED, INVALID_STATUS);
        if (this.isPurchased()) {
            this.status = SalesOrderMaterialStatus.CANCELED;
        } else {
            this.status = SalesOrderMaterialStatus.DRAFT;
        }
    }

    public Optional<String> getMaterialColorBy(SalesOrderItem item) {
        if (!this.isColorSeparated) {
            return Optional.ofNullable(this.color).filter(color -> !color.isEmpty());
        }
        var garmentColor = item.getColor();
        return this.colors.stream()
            .filter(c -> garmentColor.equals(c.getGarmentColor()))
            .findFirst()
            .map(SalesOrderMaterialColor::getMaterialColor)
            .filter(color -> !color.isEmpty());
    }

    public Optional<String> getMaterialSizeBy(SalesOrderItem item) {
        if (!this.isSizeSeparated) {
            return Optional.ofNullable(this.size).filter(size -> !size.isEmpty());
        }

        var garmentSize = item.getSize();
        return this.sizes.stream()
            .filter(s -> garmentSize.equals(s.getGarmentSize()))
            .findFirst()
            .map(SalesOrderMaterialSize::getMaterialSize)
            .filter(size -> !size.isEmpty());
    }

    private Optional<BigDecimal> getConsumptionBy(SalesOrderItem item) {
        if (!this.isConsumptionSeparated) {
            return Optional.ofNullable(this.consumption).filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0);
        }

        var garmentSize = item.getSize();
        return this.consumptions.stream()
            .filter(c -> garmentSize.equals(c.getGarmentSize()))
            .findFirst()
            .map(SalesOrderMaterialConsumption::getMaterialConsumption)
            .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0);
    }

    // todo 调查下需求数量计算逻辑是否合理
    public Optional<BigDecimal> calculateDemandQty(SalesOrderItem item) {
        var consumptionOpt = getConsumptionBy(item);

        return consumptionOpt.map(consumption -> {
            var lossRate = getLossRate() != null
                ? getLossRate().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

            return BigDecimal.valueOf(item.getTotalQuantity())
                .multiply(consumption)
                .multiply(BigDecimal.ONE.add(lossRate))
                .setScale(4, RoundingMode.HALF_UP);
        });

    }

    public boolean isSelfPurchase() {
        return this.acquireType == SalesOrderMaterialAcquireType.SELF_PURCHASE;
    }

    private boolean isPurchased() {
        return this.progress == SalesOrderMaterialProgress.PURCHASE_CONFIRMED
               || this.progress == SalesOrderMaterialProgress.PARTIAL_PURCHASE
               || this.progress == SalesOrderMaterialProgress.PURCHASE_IN_PROGRESS;
    }

    @PrePersist
    @PreUpdate
    public void tidyState() {
        // 整理采购进展
        this.isCompleted = this.progress == SalesOrderMaterialProgress.PURCHASE_CONFIRMED;
        if (this.getStatus() == SalesOrderMaterialStatus.DRAFT) {
            this.isCompleted = false;
        }

        // 整理状态
        if (this.isNew()) {
            switch (this.acquireType) {
                case FACTORY_PURCHASE:
                case CUSTOMER_PROVIDED:
                    this.progress = SalesOrderMaterialProgress.NO_NEED_TO_PURCHASE;
                    break;
                case SELF_PURCHASE:
                    this.progress = SalesOrderMaterialProgress.UNPLACED_PURCHASE;
                    break;
            }
        }
    }
}
