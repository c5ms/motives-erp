package com.motiveschina.erp.domain.bulk.bom;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.common.material.Material;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.bulk.bom.support.BulkMaterialConsumptionListConverter;
import com.motiveschina.erp.domain.bulk.bom.support.BulkMaterialSkuConfigListConverter;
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
    @Column(name = "type")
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
     * 报价单耗
     */
    @Column(name = "quotation_consumption", precision = 18, scale = 8)
    private BigDecimal quotationConsumption;

    /**
     * 订料单耗（如果是分用量,此值无效）
     */
    @Column(name = "order_consumption", precision = 18, scale = 8)
    private BigDecimal orderConsumption;

    /**
     * 是否分用量
     */
    @Column(name = "is_consumption_separated")
    private boolean isConsumptionSeparated = false;

    /**
     * 是否按SKU配置物料
     */
    @Column(name = "is_sku_based")
    private boolean isSkuBased = false;

    /**
     * SKU物料配置（当isSkuBased为true时使用）
     */
    @Convert(converter = BulkMaterialSkuConfigListConverter.class)
    @Column(name = "sku_configs", columnDefinition = "JSON")
    private List<BulkMaterialSkuConfig> skuConfigs = Lists.newArrayList();

    /**
     * 排序
     */
    @Column(name = "sort_num")
    private Integer sortNum;

    /**
     * 物料用量配置（按尺码）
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

    /**
     * 客户物料编码
     */
    @Column(name = "customer_material_code", length = 100)
    private String customerMaterialCode;

    /**
     * 是否客户指定物料
     */
    @Column(name = "is_customer_specified")
    private boolean isCustomerSpecified = false;

    public Optional<Long> getMaterialBySku(String skuCode) {
        if (!this.isSkuBased) {
            return Optional.ofNullable(this.material).map(Material::getId);
        }
        if (skuCode == null || skuCode.isEmpty()) {
            return Optional.empty();
        }
        return this.skuConfigs.stream()
            .filter(config -> skuCode.equals(config.getSkuCode()))
            .findFirst()
            .map(BulkMaterialSkuConfig::getMaterialId);
    }

    public BigDecimal getConsumptionBy(String garmentSize) {
        if (!this.isConsumptionSeparated) {
            return Optional.ofNullable(this.orderConsumption)
                .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
                .orElse(BigDecimal.ZERO);
        }

        if (garmentSize == null || garmentSize.isEmpty()) {
            return Optional.ofNullable(this.orderConsumption)
                .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
                .orElse(BigDecimal.ZERO);
        }

        return this.consumptions.stream()
            .filter(c -> Strings.CI.equals(garmentSize, c.getGarmentSize()))
            .findFirst()
            .map(BulkMaterialConsumption::getOrderConsumption)
            .filter(consumption -> consumption.compareTo(BigDecimal.ZERO) > 0)
            .orElse(BigDecimal.ZERO);
    }

    public void confirm() {
        AssertionUtils.must(this.hasConsumption(), "物料用量未配置，不可确认");
        this.status = BulkMaterialStatus.CONFIRMED;
    }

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
                .map(BulkMaterialConsumption::getOrderConsumption)
                .anyMatch(c -> Objects.nonNull(c) && NumberUtil.isGreater(c, BigDecimal.ZERO));
        }
        if (null == this.orderConsumption) {
            return false;
        }
        return NumberUtil.isGreater(this.orderConsumption, BigDecimal.ZERO);
    }

    public boolean isCompleted() {
        return this.progress == BulkMaterialProgress.COMPLETED;
    }

    public boolean isConformed() {
        return this.status == BulkMaterialStatus.CONFIRMED;
    }

    public boolean canGenerateMaterialPlan() {
        return this.acquireType == BulkMaterialAcquireType.SELF_PURCHASE && this.status == BulkMaterialStatus.CONFIRMED;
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
