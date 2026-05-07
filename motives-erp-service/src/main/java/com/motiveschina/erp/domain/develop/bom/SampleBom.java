package com.motiveschina.erp.domain.develop.bom;

import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.develop.order.SampleOrder;
import com.motiveschina.erp.domain.develop.order.SampleOrderItem;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequest;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestStatus;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static jakarta.persistence.FetchType.LAZY;

/**
     * 样品BOM明细
     * 只能选择物料字典，不能手填品名品号
     *
     * <h3>物料来源类型</h3>
     * <ul>
     *   <li>我司采购：需要创建样料采购单</li>
     *   <li>客户提供：直接标记齐备</li>
     * </ul>
     *
     * <h3>物料配置模式</h3>
     * <ul>
     *   <li>统一物料：所有条目使用同一物料</li>
     *   <li>分色分码：每个条目可配置不同物料</li>
     * </ul>
     *
     * <h3>计算公式</h3>
     * <ul>
     *   <li>公式：需求量 = 采购单耗 × 条目数量</li>
     *   <li>公式：总需求量 = Σ(skuConfigs.demandQty)</li>
     * </ul>
     *
     * <h3>齐备规则</h3>
     * <ul>
     *   <li>齐备来源：PURCHASED(采购完成)/MANUAL(手动标记)/CUSTOMER(客供料到达)</li>
     *   <li>规则：齐备状态基于样料申请单完成状态自动计算</li>
     *   <li>场景：无样料申请单时允许手动标记齐备</li>
     * </ul>
     */
    @Entity
    @Table(name = "sample_bom")
    @Getter
    @Setter
    @FieldNameConstants
    public class SampleBom extends AbstractDomainRoot {

/**
     * 齐备来源枚举
         */
        public enum ReadySource {
            COMPLETED,  // 标记完成（样料申请单COMPLETED）
            MANUAL      // 手动标记（利用库存等场景）
        }

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sample_order_id")
    private SampleOrder sampleOrder;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialCategory category;

    @Column(name = "purchase_consumption", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseConsumption;

    @Enumerated(EnumType.STRING)
    @Column(name = "acquire_type", length = 20)
    private SampleBomAcquireType acquireType = SampleBomAcquireType.SELF_PURCHASE;

    @Column(name = "is_sku_based")
    private Boolean isSkuBased = false;

    @Type(JsonType.class)
    @Column(name = "sku_configs", columnDefinition = "JSON")
    private List<SampleBomSkuConfig> skuConfigs = new ArrayList<>();

    @Column(name = "total_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalDemandQty = BigDecimal.ZERO;

    @Column(name = "is_ready")
    private Boolean isReady = false;

    @Column(name = "ready_source", length = 20)
    private String readySource;

    @Column(name = "remark", length = 500)
    private String remark;

    /**
     * 标记已齐备（手动标记）
     * 场景：利用库存、无需采购等特殊情况
     */
    public void markReady() {
        this.isReady = true;
        this.readySource = ReadySource.MANUAL.name();
    }

    /**
     * 取消齐备标记
     * 规则：打样单未开始生产时允许取消
     */
    public void cancelReady() {
        this.isReady = false;
        this.readySource = null;
    }

    /**
     * 计算齐备状态（基于样料申请单）
     * 规则：所有样料申请单状态为COMPLETED时齐备
     * 场景：无样料申请单时保留当前isReady值（可能已手动标记）
     *
     * @param requests 样料申请单列表
     * @return 是否齐备
     */
    public boolean calculateIsReady(List<SampleMaterialRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return this.isReady;
        }

        boolean allCompleted = requests.stream()
            .allMatch(r -> r.getStatus() == SampleMaterialRequestStatus.COMPLETED);

        if (allCompleted) {
            this.readySource = ReadySource.COMPLETED.name();
        } else {
            this.readySource = null;
        }

        return allCompleted;
    }

    /**
     * 计算需求量
     * 规则：无打样条目时禁止计算
     * 规则：统一物料模式必须有采购单耗和物料字典
     * 规则：分用料模式必须有采购单耗
     */
    public void calculateDemandQty(List<SampleOrderItem> orderItems) {
        AssertionUtils.must(!orderItems.isEmpty(), "无打样条目，无法计算需求量");

        if (!Boolean.TRUE.equals(this.isSkuBased)) {
            AssertionUtils.must(this.material != null, "统一物料模式下物料字典未选择，无法计算需求量");
            AssertionUtils.must(this.purchaseConsumption != null, "采购单耗未填写，无法计算需求量");
        } else {
            AssertionUtils.must(this.purchaseConsumption != null, "分用料模式下采购单耗未填写，无法计算需求量");
        }

        if (!Boolean.TRUE.equals(this.isSkuBased)) {
            this.skuConfigs = new ArrayList<>();
        }

        for (SampleOrderItem orderItem : orderItems) {
            if (orderItem.getQuantity() == null || orderItem.getQuantity() <= 0) {
                continue;
            }

            SampleBomSkuConfig config;
            if (Boolean.TRUE.equals(this.isSkuBased)) {
                config = this.skuConfigs.stream()
                    .filter(c -> c.getSampleOrderItemId() != null && c.getSampleOrderItemId().equals(orderItem.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        SampleBomSkuConfig newConfig = new SampleBomSkuConfig();
                        newConfig.setSampleOrderItemId(orderItem.getId());
                        this.skuConfigs.add(newConfig);
                        return newConfig;
                    });
            } else {
                config = new SampleBomSkuConfig();
                config.setSampleOrderItemId(orderItem.getId());
            }

            BigDecimal demandQty = this.purchaseConsumption
                .multiply(BigDecimal.valueOf(orderItem.getQuantity()))
                .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
            config.setDemandQty(demandQty);

            if (!Boolean.TRUE.equals(this.isSkuBased)) {
                config.setMaterialId(this.material.getId());
                this.skuConfigs.add(config);
            }
        }

        this.totalDemandQty = getTotalDemandQty();
    }

    /**
     * 获取总需求量
     * 公式：总需求量 = Σ(skuConfigs.demandQty)
     */
    public BigDecimal getTotalDemandQty() {
        if (skuConfigs == null || skuConfigs.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return skuConfigs.stream()
            .filter(c -> c.getDemandQty() != null)
            .map(SampleBomSkuConfig::getDemandQty)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * 是否可创建样料采购单
     * 规则：我司采购类型且有需求量
     */
    public boolean canCreateSampleMaterialRequest() {
        return this.acquireType == SampleBomAcquireType.SELF_PURCHASE
            && this.getTotalDemandQty().compareTo(BigDecimal.ZERO) > 0;
    }
}
