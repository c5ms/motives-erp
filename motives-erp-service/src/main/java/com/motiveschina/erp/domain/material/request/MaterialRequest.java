package com.motiveschina.erp.domain.material.request;

import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.inventory.transfer.MaterialTransferSchedule;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturn;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// 物料需求
// 业务定位：订单层面的物料需求汇总，用于采购计划和调拨计划的生成依据
// 职责：
// 1. 记录采购维度的物料需求（需求量、采购量、调拨量、待获取量）
// 2. 记录生产维度的物料需求（生产需求量、采购分发需求量、已发料数量）
// 3. 记录核料信息（实际剩余、实际消耗、预期消耗、预期剩余）
// 数据来源：由备料计算（BOM生效）自动生成，非人工申请
@Entity
@Table(name = "material_request")
@Getter
@Setter
@FieldNameConstants
public class MaterialRequest extends AbstractDomainRoot {

    // 物料信息，来源于 BOM 明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 供应商，来源于 BOM 明细的采购信息
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // ==================== 采购维度数量字段 ====================

    // 需求量，采购维度的物料需求总量
    // 公式：demandQty = sum(订单数量 × 采购单耗)
    // 来源：BOM 生效时由备料计算生成
    @Column(name = "demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal demandQty = BigDecimal.ZERO;

    // 采购量，已安排采购计划的数量
    // 来源：采购计划安排时更新
    @Column(name = "purchase_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    // 调拨量，已安排调拨计划的数量
    // 来源：调拨计划安排时更新
    @Column(name = "transfer_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal transferQty = BigDecimal.ZERO;

    // 待获取量，尚未安排采购或调拨的数量
    // 公式：pendingQty = demandQty - purchaseQty - transferQty
    // 来源：由需求量、采购量、调拨量计算得出
    @Column(name = "pending_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal pendingQty = BigDecimal.ZERO;

    // ==================== 关联实体 ====================

    // 大货订单，来源于 BOM 所属订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 大货 BOM，来源于 BOM 生效
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_bom_id")
    private BulkBom bulkBom;

    // 大货物料，来源于 BOM 明细
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    // VAS BOM，VAS 场景下的 BOM 关联
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    // 客户，来源于订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式，来源于订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 状态，EFFECTIVE（有效）或 INVALID（无效）
    // 来源：由备料计算自动设置
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private MaterialRequestStatus status = MaterialRequestStatus.EFFECTIVE;

    // 分类，BULK（大货）或 VAS（增值服务）
    // 来源：由备料计算根据 BOM 类型自动设置
    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private MaterialRequestCategory category = MaterialRequestCategory.BULK;

    // 明细列表，按订单明细拆分的物料需求
    // 来源：BOM 生效时由备料计算生成
    @OneToMany(mappedBy = "materialRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialRequestItem> items = new ArrayList<>();

    // 是否采购完成，来源：采购计划安排时判断
    @Column(name = "is_purchased", columnDefinition = "boolean default false")
    private Boolean isPurchased = false;

    // 是否客供料，来源：BOM 明细的客供标识
    @Column(name = "is_customer_specified", columnDefinition = "boolean default false")
    private Boolean isCustomerSpecified = false;

    // ==================== 生产维度字段 ====================

    // 排产计划，排产确认时关联
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    // 工厂，来源于排产计划
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 生产需求量，生产维度的物料需求总量
    // 公式：productionDemandQty = 排产数量 × 生产单耗
    // 来源：排产确认时计算
    @Column(name = "production_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal productionDemandQty = BigDecimal.ZERO;

    // 采购分发需求量，生产维度的采购需求
    // 公式：purchaseDemandQty = 排产数量 × 采购单耗
    // 来源：排产确认时计算
    @Column(name = "purchase_demand_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseDemandQty = BigDecimal.ZERO;

    // 已发料数量，工厂已领取的物料数量
    // 来源：收料批次关联时更新
    @Column(name = "received_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receivedQty = BigDecimal.ZERO;

    // 是否就绪，标记物料是否准备好发往工厂
    // 来源：人工标记
    @Column(name = "is_ready", columnDefinition = "boolean default false")
    private Boolean isReady = false;

    // ==================== 核料字段 ====================

    // 退料单，核料时关联
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id")
    private ProductionMaterialReturn returnDoc;

    // 实际剩余数量，核料时工厂退回的剩余物料
    // 来源：核料时人工录入
    @Column(name = "actual_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualRemainQty;

    // 实际消耗数量，工厂实际使用的物料
    // 公式：actualConsumeQty = receivedQty - actualRemainQty
    // 来源：由实际剩余数量计算
    @Column(name = "actual_consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal actualConsumeQty;

    // 预期消耗数量，理论上应该消耗的物料
    // 公式：expectedConsumeQty = 生产数量 × 生产单耗
    // 来源：排产确认时计算
    @Column(name = "expected_consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedConsumeQty;

    // 预期剩余数量，理论上应该剩余的物料
    // 公式：expectedRemainQty = receivedQty - expectedConsumeQty
    // 来源：由已发料数量和预期消耗计算
    @Column(name = "expected_remain_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal expectedRemainQty;

    // 退料时间，来源：核料时记录
    @Column(name = "return_time")
    private LocalDateTime returnTime;

    // 退料人ID，来源：核料时记录
    @Column(name = "return_by")
    private Long returnBy;

    // 业务备注，来源：核料时录入
    @Column(name = "business_remark", length = 500)
    private String businessRemark;

    // 工厂备注，来源：核料时录入
    @Column(name = "factory_remark", length = 500)
    private String factoryRemark;

    // 核料时计算实际消耗数量
    public void tidyReturn() {
        if (this.actualRemainQty != null && this.receivedQty != null) {
            this.actualConsumeQty = this.receivedQty.subtract(this.actualRemainQty);
        }
    }

    // 标记物料就绪
    public void markReady() {
        this.isReady = true;
    }

    // 设置明细列表并重新计算需求量
    public MaterialRequest setItems(List<MaterialRequestItem> items) {
        this.items.clear();
        this.items.addAll(items);
        this.items.forEach(item -> item.setMaterialRequest(this));
        this.tidy();
        return this;
    }

    // 标记采购完成
    public void completePurchase() {
        this.isPurchased = true;
    }

    // 标记采购未完成
    public void pendingPurchase() {
        this.isPurchased = false;
    }

    // 判断是否有效
    public boolean isEffective() {
        return this.status == MaterialRequestStatus.EFFECTIVE;
    }

    // 判断是否为空（需求量为0或无明细）
    public boolean isEmpty() {
        return (this.demandQty == null || this.demandQty.compareTo(BigDecimal.ZERO) <= 0)
            || CollectionUtils.isEmpty(this.items);
    }

    // 判断是否有采购
    public boolean hasPurchaseAny() {
        return this.purchaseQty != null && this.purchaseQty.compareTo(BigDecimal.ZERO) > 0;
    }

    // 清空明细并重新计算
    public void clear() {
        this.items.clear();
        this.tidy();
    }

    // 重新计算需求量和待获取量
    private void tidy() {
        var activeItems = this.items.stream()
            .filter(MaterialRequestItem::isActive)
            .toList();

        var demandQty = activeItems.stream()
            .map(MaterialRequestItem::getDemandQty)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.demandQty = demandQty;
        this.pendingQty = demandQty.subtract(this.purchaseQty).subtract(this.transferQty);
        if (this.pendingQty.compareTo(BigDecimal.ZERO) < 0) {
            this.pendingQty = BigDecimal.ZERO;
        }

        if (this.isEmpty()) {
            this.status = MaterialRequestStatus.INVALID;
        } else {
            this.status = MaterialRequestStatus.EFFECTIVE;
        }
    }

    // 批量更新采购数量
    // 参数：purchases 已经安排的所有物料采购计划
    public void updateQuantity(List<PurchaseSchedule> purchases) {
        if (purchases == null || purchases.isEmpty()) {
            this.purchaseQty = BigDecimal.ZERO;
        } else {
            this.purchaseQty = purchases.stream()
                .map(PurchaseSchedule::getEffectiveQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        this.pendingQty = this.demandQty.subtract(this.purchaseQty).subtract(this.transferQty);
        if (this.pendingQty.compareTo(BigDecimal.ZERO) < 0) {
            this.pendingQty = BigDecimal.ZERO;
        }
    }

    // 更新调拨数量
    // 参数：transfers 已经安排的所有物料调拨计划
    public void updateTransferQuantity(List<MaterialTransferSchedule> transfers) {
        if (transfers == null || transfers.isEmpty()) {
            this.transferQty = BigDecimal.ZERO;
        } else {
            this.transferQty = transfers.stream()
                .map(MaterialTransferSchedule::getEffectiveQty)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        this.pendingQty = this.demandQty.subtract(this.purchaseQty).subtract(this.transferQty);
        if (this.pendingQty.compareTo(BigDecimal.ZERO) < 0) {
            this.pendingQty = BigDecimal.ZERO;
        }
    }

}
