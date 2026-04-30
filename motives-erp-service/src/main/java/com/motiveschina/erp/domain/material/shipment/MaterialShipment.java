package com.motiveschina.erp.domain.material.shipment;

import com.motiveschina.erp.domain.customs.SasNptsEmlHead;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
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

    @Column(name = "delivery_request_id", nullable = false)
    private Long deliveryRequestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id", nullable = false)
    private MaterialPurchaseReceiptItem receiptItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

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

    @Column(name = "hs_code", length = 30)
    private String hsCode;

    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "warehouse_no", length = 32)
    private OrderNo warehouseNo;

    @Column(name = "ship_quantity", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal shipQuantity = BigDecimal.ZERO;

    @Column(name = "total_gross_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalGrossWeight;

    @Column(name = "total_net_weight", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalNetWeight;

    @Column(name = "total_volume", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalVolume;

    // 公式：总金额 = 报关单价 × 出运数量
    @Column(name = "total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalAmount;

    @Column(name = "adjusted_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal adjustedAmount;

    @Column(name = "exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal exchangeRate;

    @Column(name = "cny_exchange_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal cnyExchangeRate;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    @Column(name = "profit_rate_id")
    private Long profitRateId;

    // 成本率（存储数值，用于成本率变化校验）
    @Column(name = "cost_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costRate;

    // 成本单价 = invoiceUnitPrice > 0 ? invoiceUnitPrice : contractUnitPrice
    @Column(name = "cost_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal costUnitPrice;

    // 报关单价 = 成本单价 / 成本率
    @Column(name = "customs_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsUnitPrice;

    // 清关单价 = 成本单价
    @Column(name = "clearance_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal clearanceUnitPrice;

    // 报关税率（%）= 用户输入或从月度税率查询
    @Column(name = "customs_tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsTaxRate = BigDecimal.ZERO;

    // 报关税金 = 清关单价 × 税率 × 出运数量（按合同币种）
    @Column(name = "customs_tax_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal customsTaxAmount = BigDecimal.ZERO;

    @Column(name = "is_stocked", nullable = false)
    private Boolean isStocked = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eml_head_id")
    private SasNptsEmlHead emlHead;

    @Column(name = "eml_item_no")
    private Integer emlItemNo;

    @Column(name = "supplier_customs", nullable = false)
    private Boolean supplierCustoms = false;

    @Column(name = "spilt_label")
    private String splitLabel;

    @Column(name = "incoterms", length = 50)
    private String incoterms;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "inland_origin", length = 100)
    private String inlandOrigin;

    @Column(name = "item_no")
    private Integer itemNo;

    // 公式：分摊费用（原币）= Σ(feeAllocation.allocatedAmount)，费用分摊确认后写入
    @Column(name = "allocated_shipping_cost", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedShippingCost;

    // 公式：分摊费用（美元）= 分摊费用（原币）÷ 汇率，用于成本核算统一计算
    @Column(name = "allocated_shipping_cost_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedShippingCostUsd;

    // 状态机控制 利润账入账后标记为true 防止重复入账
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
        // 公式：总金额 = 报关单价 × 出运数量
        if (customsUnitPrice != null && shipQuantity != null && shipQuantity.compareTo(BigDecimal.ZERO) > 0) {
            totalAmount = customsUnitPrice.multiply(shipQuantity).setScale(DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        } else {
            totalAmount = null;
        }
    }
}
