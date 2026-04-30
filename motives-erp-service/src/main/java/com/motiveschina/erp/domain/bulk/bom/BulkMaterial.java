package com.motiveschina.erp.domain.bulk.bom;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.user.position.PurchasePosition;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 大货物料实体。
 * 定义大货生产所需的物料清单项，包括物料、用量、采购进展等信息。
 */
@Entity
@Table(name = "bulk_bom_material")
@Getter
@Setter
@FieldNameConstants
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
    @Column(name = "category")
    private MaterialCategory category;

    /**
     * 物料分组
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private BulkBomGroup group;

    /**
     * 物料清单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bom_id")
    private BulkBom bom;

    /**
     * 用途
     */
    @Column(name = "purpose")
    private String purpose;

    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 报价单耗
     */
    @Column(name = "quotation_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal quotationConsumption;

    /**
     * 采购单耗
     */
    @Column(name = "purchase_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseConsumption;

    /**
     * 大货单耗
     */
    @Column(name = "production_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionConsumption;

    /**
     * 是否按 SKU 配置物料
     */
    @Column(name = "is_sku_based")
    private boolean isSkuBased = false;

    /**
     * SKU 物料配置（当 isSkuBased 为 true 时使用）
     */
    @Type(JsonType.class)
    @Column(name = "sku_configs", columnDefinition = "JSON")
    private List<BulkMaterialSkuConfig> skuConfigs = new ArrayList<>();

    /**
     * 排序
     */
    @Column(name = "sort_num")
    private Integer sortNum;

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

    /**
     * 采购岗位，用于数据权限过滤
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private PurchasePosition purchasePosition;

    public Optional<Long> getMaterialBySku(String skuCode) {
        if (!this.isSkuBased) {
            return Optional.ofNullable(this.material).map(Material::getId);
        }
        if (skuCode == null || skuCode.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(this.skuConfigs).orElse(Lists.newArrayList()).stream()
            .filter(config -> skuCode.equals(config.getSkuCode()))
            .findFirst()
            .map(BulkMaterialSkuConfig::getMaterialId);
    }

    public void confirm() {
        AssertionUtils.must(this.hasConsumption(), "物料用量未配置，不可确认");
        this.status = BulkMaterialStatus.CONFIRMED;
    }

    public void revoke() {
        if (this.progress.isPurchased()) {
            this.status = BulkMaterialStatus.CANCELED;
        } else {
            this.status = BulkMaterialStatus.DRAFT;
        }
    }

    private boolean hasConsumption() {
        if (null == this.purchaseConsumption) {
            return false;
        }
        return NumberUtil.isGreater(this.purchaseConsumption, BigDecimal.ZERO);
    }

    public boolean isCompleted() {
        return this.progress == BulkMaterialProgress.COMPLETED;
    }

    public boolean isConformed() {
        return this.status == BulkMaterialStatus.CONFIRMED;
    }

    public boolean canGenerateMaterialRequest() {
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
}
