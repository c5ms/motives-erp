package com.motiveschina.erp.domain.material.shipment;

import com.motiveschina.erp.domain.customs.SasNptsEmlHead;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.no.OrderNo;
import com.motiveschina.erp.domain.core.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Table(name = "material_shipment")
@Entity
@Getter
@Setter
@FieldNameConstants
public class MaterialShipment extends AbstractDomainRoot {

    // ==================== 关联实体 ====================

    @Column(name = "delivery_request_id", nullable = false)
    private Long deliveryRequestId;

    @Column(name = "customs_declaration_id")
    private Long customsDeclarationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_batch_id", nullable = false)
    private MaterialBatch materialBatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    @Column(name = "bulk_order_id")
    private Long bulkOrderId;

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

    // ==================== 数量与重量 ====================

    @Column(name = "ship_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shipQuantity = BigDecimal.ZERO;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 公式：总金额（美元）= 报关单价 × 出运数量
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;



    // ==================== 价格计算（原币→美元转换链） ====================

    // 原币币种，从采购订单获取
    @Column(name = "currency", length = 20)
    private String currency;

    // 汇率（原币/USD），例如CNY时为7.0表示1USD=7CNY，用于将原币转换为美元
    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    // 合同单价（原币），采购合同上的单价快照
    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    // 开票单价（原币），采购结算上的单价快照
    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    // 成本单价（原币）= 基础单价 ÷ 1.13（去税）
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

    // 报关单价（美元）= 清关单价（美元） ÷ 成本率
    @Column(name = "customs_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsUnitPrice;

    // 关税率（%），用户输入或从月度税率查询
    @Column(name = "tariff_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal tariffRate = BigDecimal.ZERO;

    // 关税额（美元）= 清关单价（美元） × 税率 × 出运数量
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

    @Column(name = "hs_code", length = 30)
    private String hsCode;

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "warehouse_no", length = 32)
    private OrderNo warehouseNo;

    // 品牌
    @Column(name = "brand", length = 100)
    private String brand;

    // 境内货源地
    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    @Column(name = "item_no")
    private Integer itemNo;

    @Column(name = "spilt_label")
    private String splitLabel;

    @Column(name = "supplier_customs", nullable = false)
    private Boolean supplierCustoms = false;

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
        // 公式：总金额（美元）= 出运数量 × 报关单价（基本单位单价）
        if (customsUnitPrice != null && shipQuantity != null && shipQuantity.compareTo(BigDecimal.ZERO) > 0) {
            totalAmount = customsUnitPrice.multiply(shipQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmount = null;
        }

        // 公式：关税金额（美元）= 清关单价 × 税率 × 出运数量
        if (clearanceUnitPrice != null && tariffRate != null && shipQuantity != null && shipQuantity.compareTo(BigDecimal.ZERO) > 0) {
            tariffAmount = clearanceUnitPrice.multiply(tariffRate).multiply(shipQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            tariffAmount = BigDecimal.ZERO;
        }
    }
}
