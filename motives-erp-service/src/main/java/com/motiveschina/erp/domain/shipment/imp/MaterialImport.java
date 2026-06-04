package com.motiveschina.erp.domain.shipment.imp;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.purchase.schedule.PurchaseSchedule;
import com.motiveschina.erp.domain.sys.company.Company;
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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料进口
 * <p>
 * 业务定位：领域层核心实体，记录进口物料报关数据
 */
@Entity
@Table(name = "material_import")
@Getter
@Setter
@FieldNameConstants
public class MaterialImport extends AbstractDomainRoot {

    // ==================== 关联实体 ====================

    // 上游关联 进口单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "import_order_id")
    private ImportOrder importOrder;

    // 上游关联 采购排产 来源
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_schedule_id")
    private PurchaseSchedule purchaseSchedule;

    // 上游关联 采购订单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    // 上游关联 大货订单 可选
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 上游关联 物料 必填
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    // 上游关联 供应商 必填
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    // 上游关联 收货工厂 必填
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id", nullable = false)
    private Factory receiveFactory;

    // 上游关联 公司主体 必填
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // 上游关联 客户 可选
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 上游关联 款式 可选
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // ==================== 数量与重量 ====================

    // 用户输入 进口数量 必填（有码单发票确定）
    @Column(name = "import_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal importQty;

    // 用户输入 总毛重 海关必填
    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    // 用户输入 总净重 海关必填
    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    // 用户输入 总体积 可选
    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 用户输入 总件数 可选
    @Column(name = "total_packages")
    private Integer totalPackages;

    // 用户输入 包装方式 可选
    @Column(name = "packaging_method", length = 200)
    private String packagingMethod;

    // ==================== 价格计算 ====================

    // 用户输入 采购币种
    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    // 用户输入 汇率（原币→美元）
    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    // 用户输入 合同单价（原币）报关依据
    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    // 计算 报关单价（美元）
    @Column(name = "customs_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsUnitPrice;

    // 计算 总金额（原币）
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    // 用户输入 税率 成本核算
    @Column(name = "tariff_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffRate;

    // 计算 税金（美元）
    @Column(name = "tariff_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffAmount;

    // ==================== 报关信息 ====================

    // 用户输入 HS编码
    @Column(name = "hs_code", length = 50)
    private String hsCode;

    // 用户输入 品牌
    @Column(name = "brand", length = 100)
    private String brand;

    // 用户输入 国内产地
    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    // ==================== 状态控制 ====================

    // 状态机控制 是否入库
    @Column(name = "is_stocked", nullable = false)
    private Boolean isStocked = false;

    // 状态机控制 是否已入利润账
    @Column(name = "is_profit_ledgered")
    private Boolean isProfitLedgered = false;

    // ==================== 分配关系 ====================

    // 下游关联 保税物料列表
    @OneToMany(mappedBy = "materialImport", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialBonded> materialBondeds = new ArrayList<>();

    // ==================== 数据整理 ====================

    // 公式：报关单价(美元) = 合同单价(原币) ÷ 汇率
    // 公式：总金额(原币) = 合同单价 × 进口数量
    // 公式：税金(美元) = 报关单价 × 税率 × 进口数量
    @PrePersist
    @PreUpdate
    public void tidy() {
        // 步骤1：计算报关单价
        if (contractUnitPrice != null && exchangeRate != null && exchangeRate.compareTo(BigDecimal.ZERO) > 0) {
            customsUnitPrice = contractUnitPrice.divide(exchangeRate, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        // 步骤2：计算总金额
        if (contractUnitPrice != null && importQty != null) {
            totalAmount = contractUnitPrice.multiply(importQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
        // 步骤3：计算税金
        if (customsUnitPrice != null && tariffRate != null && importQty != null) {
            tariffAmount = customsUnitPrice.multiply(tariffRate).multiply(importQty).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        }
    }

    // ==================== 业务方法 ====================

    public boolean canProfit() {
        return !Boolean.TRUE.equals(isProfitLedgered);
    }

    public void markProfitLedgered() {
        this.isProfitLedgered = true;
    }

    public void clearProfitLedgered() {
        this.isProfitLedgered = false;
    }
}