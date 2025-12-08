package com.motiveschina.erp.domain.order;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialSizeListConverter;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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
     * 物料分类
     */
    @Column(name = "subcategory", nullable = false)
    private String subcategory;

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
     * 物料ID
     */
    @Column(name = "material_id")
    private Long materialId;

    /**
     * 规格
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
     * 是否可采购
     */
    private boolean isPurchasable = false;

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
        if (this.progress.isPurchased()) {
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

    private BigDecimal getConsumptionBy(SalesOrderItem item) {
        if (!this.isConsumptionSeparated) {
            return Optional.ofNullable(this.consumption)
                .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
                .orElse(BigDecimal.ZERO);
        }

        var garmentSize = item.getSize();
        return this.consumptions.stream()
            .filter(c -> garmentSize.equals(c.getGarmentSize()))
            .findFirst()
            .map(SalesOrderMaterialConsumption::getMaterialConsumption)
            .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
            .orElse(BigDecimal.ZERO);
    }

    // todo 调查下需求数量计算逻辑是否合理
    public BigDecimal calculateDemandQty(SalesOrderItem item) {
        var consumption = getConsumptionBy(item);
        var lossRate = getLossRate() != null
            ? getLossRate().divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        return BigDecimal.valueOf(item.getTotalQuantity())
            .multiply(consumption)
            .multiply(BigDecimal.ONE.add(lossRate))
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);

    }


    /**
     * 是否准备完成
     *
     * @return true 表示该物料已经可以采购
     */
    public boolean isEffective() {
        return this.status == SalesOrderMaterialStatus.SUBMITTED
            && this.execution.isEffective();
    }

    /**
     * 是否是公司自行采购
     *
     * @return true 表示是公司自己采购
     */
    public boolean isSelfPurchase() {
        return this.acquireType == SalesOrderMaterialAcquireType.SELF_PURCHASE;
    }


    @PrePersist
    @PreUpdate
    public void tidyState() {
        // 整理采购进展
        // todo 物料清单的满足状态计算逻辑需要完善
        this.isCompleted = this.demandQty.compareTo(this.acquiredQty) <= 0;
        if (NumberUtil.isLessOrEqual(this.demandQty, BigDecimal.ZERO)) {
            this.isCompleted = false;
        }
        this.isPurchasable = this.isEffective() && !this.isCompleted && this.isSelfPurchase();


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
