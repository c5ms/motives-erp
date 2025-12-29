package com.motiveschina.erp.domain.order;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.BulkMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.BulkMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.BulkMaterialSizeListConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.core.ErrorCode;
import com.motiveschina.erp.framework.core.SimpleErrorCode;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "bulk_material")
@Getter
@Setter
public class BulkMaterial extends AbstractDomainRoot {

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
    @Column(name = "type", nullable = false)
    private String type;

    /**
     * 订单执行计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private BulkPlan plan;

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
    @Convert(converter = BulkMaterialColorListConverter.class)
    @Column(name = "colors", columnDefinition = "JSON")
    private List<BulkMaterialColor> colors = Lists.newArrayList();

    /**
     * 物料用色配置
     */
    @Convert(converter = BulkMaterialSizeListConverter.class)
    @Column(name = "sizes", columnDefinition = "JSON")
    private List<BulkMaterialSize> sizes = Lists.newArrayList();

    /**
     * 物料用量配置
     */
    @Convert(converter = BulkMaterialConsumptionListConverter.class)
    @Column(name = "consumptions", columnDefinition = "JSON")
    private List<BulkMaterialConsumption> consumptions = Lists.newArrayList();

    /**
     * 采购进展
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "progress", length = 50)
    private BulkMaterialProgress progress = BulkMaterialProgress.PENDING;

    /**
     * 获取方式 (采购、客供、工厂采购)
     */
    @Column(name = "purchase_type", length = 50)
    private BulkMaterialAcquireType acquireType = BulkMaterialAcquireType.SELF_PURCHASE;

    /**
     * 状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BulkMaterialStatus status = BulkMaterialStatus.DRAFT;


    public Optional<String> getMaterialColorBy(BulkOrderItem item) {
        if (!this.isColorSeparated) {
            return Optional.ofNullable(this.color).filter(color -> !color.isEmpty());
        }
        var garmentColor = item.getColor();
        return this.colors.stream()
            .filter(c -> garmentColor.equals(c.getGarmentColor()))
            .findFirst()
            .map(BulkMaterialColor::getMaterialColor)
            .filter(color -> !color.isEmpty());
    }

    public Optional<String> getMaterialSizeBy(BulkOrderItem item) {
        if (!this.isSizeSeparated) {
            return Optional.ofNullable(this.size).filter(size -> !size.isEmpty());
        }

        var garmentSize = item.getSize();
        return this.sizes.stream()
            .filter(s -> garmentSize.equals(s.getGarmentSize()))
            .findFirst()
            .map(BulkMaterialSize::getMaterialSize)
            .filter(size -> !size.isEmpty());
    }

    public BigDecimal getConsumptionBy(BulkOrderItem item) {
        if (!this.isConsumptionSeparated) {
            return Optional.ofNullable(this.consumption)
                .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
                .orElse(BigDecimal.ZERO);
        }

        var garmentSize = item.getSize();
        return this.consumptions.stream()
            .filter(c -> garmentSize.equals(c.getGarmentSize()))
            .findFirst()
            .map(BulkMaterialConsumption::getMaterialConsumption)
            .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
            .orElse(BigDecimal.ZERO);
    }

    /**
     * 提交物料
     */
    public void submit() {
        AssertionUtils.must(this.hasConsumption(), INVALID_STATUS.message("物料用量未配置，不可提交"));
        this.status = BulkMaterialStatus.SUBMITTED;
    }

    /**
     * 撤销物料
     */
    public void revoke() {
        if (this.progress.isHasPurchased()) {
            this.status = BulkMaterialStatus.CANCELED;
        } else {
            this.status = BulkMaterialStatus.DRAFT;
        }
    }

    private boolean hasConsumption() {
        if (this.isConsumptionSeparated) {
            if (CollectionUtils.isEmpty(this.consumptions)) {
                return false;
            }
            return this.consumptions.stream().anyMatch(c -> NumberUtil.isGreater(c.getMaterialConsumption(), BigDecimal.ZERO));
        }
        if (null == this.consumption) {
            return false;
        }
        return NumberUtil.isGreater(this.consumption, BigDecimal.ZERO);
    }


    public boolean isCompleted() {
        return this.progress == BulkMaterialProgress.COMPLETED;
    }


    /**
     * 是否可以计算MRP
     *
     * @return true 表示该物料已经可以计算MRP，false 表示该物料不能计算MRP
     */
    public boolean isReadyForMrp() {
        return this.acquireType == BulkMaterialAcquireType.SELF_PURCHASE && this.status == BulkMaterialStatus.SUBMITTED;
    }

    @PrePersist
    @PreUpdate
    public void initialize() {
        if (this.getAcquireType() == BulkMaterialAcquireType.FACTORY_PURCHASE) {
            this.progress = BulkMaterialProgress.EXEMPT;
        }
        if (this.getAcquireType() == BulkMaterialAcquireType.CUSTOMER_PROVIDED) {
            this.progress = BulkMaterialProgress.EXEMPT;
        }
        if (this.getAcquireType() == BulkMaterialAcquireType.SELF_PURCHASE) {
            if (this.progress == BulkMaterialProgress.EXEMPT) {
                this.progress = BulkMaterialProgress.PENDING;
            }
        }
    }

    public void completePurchase() {
        this.progress = BulkMaterialProgress.COMPLETED;
    }

    public void pendingPurchase(long scheduleCount) {
        if (scheduleCount > 0) {
            this.progress = BulkMaterialProgress.IN_PROGRESS;
        } else {
            this.progress = BulkMaterialProgress.PENDING;
        }
    }
}
