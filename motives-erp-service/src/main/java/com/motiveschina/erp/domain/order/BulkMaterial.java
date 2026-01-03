package com.motiveschina.erp.domain.order;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.support.BulkMaterialColorListConverter;
import com.motiveschina.erp.domain.order.support.BulkMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.order.support.BulkMaterialSizeListConverter;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.Strings;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = "bulk_material")
@Getter
@Setter
public class BulkMaterial extends AbstractDomainRoot {

    /**
     * 物料
     */
    @ManyToOne
    @JoinColumn(name = "material_id")
    private Material material;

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
     * 物料描述
     */
    @Column(name = "name", length = 200)
    private String name;

    /**
     * 部位
     */
    @Column(name = "part")
    private String part;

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
            .filter(c -> Strings.CI.equals(garmentColor, c.getGarmentColor()))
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
            .filter(c -> Strings.CI.equals(garmentSize, c.getGarmentSize()))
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
            .filter(c -> Strings.CI.equals(garmentSize, c.getGarmentSize()))
            .findFirst()
            .map(BulkMaterialConsumption::getMaterialConsumption)
            .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
            .orElse(BigDecimal.ZERO);
    }

    /**
     * 提交物料
     */
    public void confirm() {
        AssertionUtils.must(this.hasConsumption(), "物料用量未配置，不可确认");
        this.status = BulkMaterialStatus.CONFIRMED;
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
            return this.consumptions.stream()
                .map(BulkMaterialConsumption::getMaterialConsumption)
                .anyMatch(c -> Objects.nonNull(c) && NumberUtil.isGreater(c, BigDecimal.ZERO));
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
    public boolean canGenerateMaterialPlan() {
        return this.acquireType == BulkMaterialAcquireType.SELF_PURCHASE && this.status == BulkMaterialStatus.CONFIRMED;
    }

    public boolean isConformed() {
        return this.status == BulkMaterialStatus.CONFIRMED;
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
            this.progress = BulkMaterialProgress.ONGOING;
        } else {
            this.progress = BulkMaterialProgress.PENDING;
        }
    }
}
