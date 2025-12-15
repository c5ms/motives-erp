package com.motiveschina.erp.domain.order;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.SalesOrderMaterialSizeListConverter;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.mrp.MrpTracking;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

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
    @JoinColumn(name = "plan_id", nullable = false)
    private SalesOrderPlan plan;

    /**
     * 款号
     */
    @Column(name = "style_no")
    private String styleNo;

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
    @Column(name = "demand_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.valueOf(0);

    /**
     * 已获取数量
     */
    @Column(name = "acquired_qty", nullable = false, precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal acquiredQty = BigDecimal.valueOf(0);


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
     * 物料用色配置
     */
    @Convert(converter = SalesOrderMaterialSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<SalesOrderMaterialSize> sizes = Lists.newArrayList();

    /**
     * 物料用量配置
     */
    @Convert(converter = SalesOrderMaterialConsumptionListConverter.class)
    @Column(name = "consumptions", columnDefinition = "JSON")
    private List<SalesOrderMaterialConsumption> consumptions = Lists.newArrayList();

    /**
     * 采购进展
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "progress", length = 50)
    private SalesOrderMaterialProgress progress = SalesOrderMaterialProgress.PENDING;

    /**
     * 获取方式 (采购、客供、工厂采购)
     */
    @Column(name = "purchase_type", length = 50)
    private SalesOrderMaterialAcquireType acquireType = SalesOrderMaterialAcquireType.SELF_PURCHASE;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private SalesOrderMaterialStatus status = SalesOrderMaterialStatus.DRAFT;

    /**
     * 提交物料
     */
    public void submit() {
        AssertionUtils.mustNot(this.status == SalesOrderMaterialStatus.SUBMITTED, INVALID_STATUS);
        AssertionUtils.mustNot(this.hasConsumption(), INVALID_STATUS.message("物料用量为0，不可提交"));
        this.status = SalesOrderMaterialStatus.SUBMITTED;
    }

    /**
     * 撤销物料
     */
    public void revoke() {
        AssertionUtils.must(this.status == SalesOrderMaterialStatus.SUBMITTED, INVALID_STATUS);
        AssertionUtils.mustNot(this.hasAcquired(), INVALID_STATUS.message("该物料已采购，不能撤销"));
        if (this.hasAcquired()) {
            this.status = SalesOrderMaterialStatus.CANCELED;
        } else {
            this.status = SalesOrderMaterialStatus.DRAFT;
        }
    }


    private boolean hasConsumption() {
        if (this.isColorSeparated) {
            return NumberUtil.nullToZero(this.consumption).compareTo(BigDecimal.ZERO) >= 0;
        }
        return CollectionUtils.isNotEmpty(this.consumptions);
    }

    /**
     * 作废物料
     */
    public void invalidate() {
        this.status = SalesOrderMaterialStatus.INVALID;
    }

    /**
     * 是否有采购过
     */
    public boolean hasAcquired() {
        return this.acquiredQty.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 是否采购完成
     */
    public boolean isCompleted() {
        return this.progress == SalesOrderMaterialProgress.COMPLETED;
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
     * 是否可以计算MRP
     *
     * @return true 表示该物料已经可以计算MRP，false 表示该物料不能计算MRP
     */
    public boolean isReadyForMrp() {
        if (this.progress == SalesOrderMaterialProgress.EXEMPT) {
            return false;
        }
        if (this.status != SalesOrderMaterialStatus.SUBMITTED) {
            return false;
        }
        return this.acquireType == SalesOrderMaterialAcquireType.SELF_PURCHASE;
    }


    @PrePersist
    public void initialize() {
        this.progress = switch (this.acquireType) {
            case FACTORY_PURCHASE, CUSTOMER_PROVIDED -> SalesOrderMaterialProgress.EXEMPT;
            case SELF_PURCHASE -> SalesOrderMaterialProgress.PENDING;
        };
    }

    public void updateProgress(List<? extends MrpTracking> plans) {
        if (plans == null || plans.isEmpty()) {
            this.demandQty = BigDecimal.ZERO;
            this.acquiredQty = BigDecimal.ZERO;
            this.progress = SalesOrderMaterialProgress.PENDING;
            return;
        }

        var totalDemandQty = plans.stream()
            .map(MrpTracking::getDemandQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalAcquiredQty = plans.stream()
            .map(MrpTracking::getAcquiredQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.demandQty = totalDemandQty;
        this.acquiredQty = totalAcquiredQty;

        var allPending = plans.stream().allMatch(MrpTracking::isPendingAll);
        var allCompleted = plans.stream().allMatch(MrpTracking::hasAcquiredAll);
        var anyAcquired = plans.stream().anyMatch(MrpTracking::hasAcquiredAny);

        if (allCompleted) {
            if (totalDemandQty.compareTo(BigDecimal.ZERO) <= 0) {
                this.progress = SalesOrderMaterialProgress.PENDING;
            } else {
                this.progress = SalesOrderMaterialProgress.COMPLETED;
            }
        } else if (allPending) {
            this.progress = SalesOrderMaterialProgress.PENDING;
        } else if (anyAcquired) {
            this.progress = SalesOrderMaterialProgress.IN_PROGRESS;
        } else {
            this.progress = SalesOrderMaterialProgress.PENDING;
        }
    }
}
