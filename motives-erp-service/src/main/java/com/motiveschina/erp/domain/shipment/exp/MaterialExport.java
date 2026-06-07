package com.motiveschina.erp.domain.shipment.exp;

import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.shipment.imp.MaterialImport;
import com.motiveschina.erp.domain.shipment.singwindow.SasNptsEmlHead;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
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

@Table(name = "material_export")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialExport extends AbstractDomainRoot {

    // ==================== 关联实体 ====================

    @Column(name = "export_order_id")
    private Long exportOrderId;

    // 规则：出运单ID必填，物料出运必须关联出运单
    @Column(name = "bulk_shipment_order_id")
    private Long bulkShipmentOrderId;

    @Column(name = "material_export_order_id")
    private Long materialExportOrderId;

    // 订舱单ID，从出货单继承
    @Column(name = "booking_id")
    private Long bookingId;

    // 采购排产ID（来源），用于后续生成 MaterialBatch 时关联
    @Column(name = "purchase_schedule_id")
    private Long purchaseScheduleId;

    // 来源进口物料（保税复出口场景），非空时表示此物料来自进口而非采购排产
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_import_id")
    private MaterialImport materialImport;

    @Enumerated(EnumType.STRING)
    @Column(name = "export_type", length = 20)
    private MaterialExportType exportType = MaterialExportType.GENERAL_TRADE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_batch_id")
    private MaterialBatch materialBatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // ==================== 数量与重量 ====================

    @Column(name = "export_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exportQuantity;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    @Column(name = "total_packages")
    private Integer totalPackages;

    @Column(name = "packaging_method", length = 200)
    private String packagingMethod;

    // 公式：总金额（美元）= 报关单价 × 出运数量
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;


    // ==================== 价格计算（原币→美元转换链） ====================

    // 采购币种，从采购订单获取
    @Column(name = "purchase_currency", length = 20)
    private String purchaseCurrency;

    // 汇率（原币/USD），例如CNY时为7.0表示1USD=7CNY，用于将原币转换为美元
    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    // 合同单价（原币），采购合同上的单价快照
    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    // 开票单价（原币），采购结算上的单价快照
    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    // 成本单价（原币）= 基础单价 ÷ (1 + 合同税率/100)（去税），合同税率为空或零时不去税
    // 公式：基础单价 = 开票单价 > 0 ? 开票单价 : 合同单价
    @Column(name = "cost_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costUnitPrice;

    // 清关单价（美元）= 成本单价（原币） ÷ 汇率
    @Column(name = "clearance_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal clearanceUnitPrice;

    // 成本率，从利润率配置获取，用于计算报关单价
    @Column(name = "cost_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costRate;

    // 利润率配置ID，用于追溯成本率来源
    @Column(name = "profit_rate_id")
    private Long profitRateId;

    // 报关单价（美元）= 成本单价（原币） ÷ 汇率 ÷ 成本率
    @Column(name = "customs_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsUnitPrice;

    // 总税率（%）= Σ各税种税率，用户输入或从月度税率查询
    @Column(name = "tariff_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffRate = BigDecimal.ZERO;

    // 关税额（美元）= 清关单价（美元） × 总税率 × 出运数量
    @Column(name = "tariff_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffAmount = BigDecimal.ZERO;

    // ==================== 运输成本 ====================

    // 运输成本（原币）= Σ(feeAllocation.allocatedAmount)，运输成本分摊确认后写入
    @Column(name = "allocated_shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedShippingCost;

    // 运输成本（美元）= 运输成本（原币）÷ 汇率，用于成本核算统一计算
    @Column(name = "allocated_shipping_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedShippingCostUsd;

    // ==================== 报关信息 ====================

    @Column(name = "hs_code", length = 50)
    private String hsCode;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    @Column(name = "item_no")
    private Integer itemNo;

    @Column(name = "spilt_label")
    private String splitLabel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    @Column(name = "eml_item_no")
    private Integer emlItemNo;

    // ==================== 状态控制 ====================

    @Column(name = "is_stocked", nullable = false)
    private Boolean isStocked = false;

    // 利润账入账后标记为true，防止重复入账
    @Column(name = "is_profit_ledgered")
    private Boolean isProfitLedgered = false;

    // 供应商自报关，true表示供应商自行报关，该物料不在出口委托中展示
    @Column(name = "is_supplier_self_declaration", nullable = false)
    private Boolean isSupplierSelfDeclaration = false;

    public boolean canProfit() {
        return !Boolean.TRUE.equals(isProfitLedgered);
    }

    public void markProfitLedgered() {
        this.isProfitLedgered = true;
    }

    public void clearProfitLedgered() {
        this.isProfitLedgered = false;
    }

    @PrePersist
    @PreUpdate
    public void tidy() {
        // 公式：总金额（美元）= 出口数量 × 报关单价（基本单位单价）
        if (customsUnitPrice != null && exportQuantity != null && exportQuantity.compareTo(BigDecimal.ZERO) > 0) {
            totalAmount = customsUnitPrice.multiply(exportQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmount = null;
        }

        // 公式：关税金额（美元）= 清关单价 × 总税率 × 出口数量
        if (clearanceUnitPrice != null && tariffRate != null && exportQuantity != null && exportQuantity.compareTo(BigDecimal.ZERO) > 0) {
            tariffAmount = clearanceUnitPrice.multiply(tariffRate).multiply(exportQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            tariffAmount = BigDecimal.ZERO;
        }
    }
}
