package com.motiveschina.erp.domain.bulk.cost;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.financial.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.domain.shared.no.OrderNoJpaConverter;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料成本明细
 * <p>
 * 物料消耗成本的最小粒度明细，追溯收料批次和台账扣减。
 * </p>
 *
 * <h3>业务定位</h3>
 * <ul>
 *   <li>定位：物料成本明细行</li>
 *   <li>中文：物料成本明细</li>
 *   <li>粒度：收料批次</li>
 * </ul>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>追溯收料明细、结算单、合同来源</li>
 *   <li>FIFO扣减台账余额</li>
 *   <li>计算物料消耗成本（原币/USD）</li>
 *   <li>关联物料出运费用分摊</li>
 * </ul>
 */
@Table(name = "bulk_material_cost")
@Entity
@Getter
@Setter
@FieldNameConstants
public class BulkMaterialCost extends AbstractDomainRoot {

    // 成本单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_cost_id")
    private BulkShipmentCost shipmentCost;

    // 出货单ID（直接字段，避免懒加载）
    @Column(name = "bulk_shipment_id", insertable = false, updatable = false)
    private Long bulkShipmentId;

    // 出货单
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_shipment_id")
    private BulkShipment bulkShipment;

    // 收料明细，继承自 receiptItem
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id")
    private MaterialPurchaseReceiptItem receiptItem;

    // 收料单，继承自 receiptItem.receipt
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id")
    private MaterialPurchaseReceipt receipt;

    // 结算单，继承自 receiptItem.settlement
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id")
    private MaterialPurchaseSettlement settlement;

    // 排产，继承自 receiptItem.productionSchedule
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    // 物料，继承自 receiptItem.material
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    // 供应商，继承自 receiptItem.supplier
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 工厂，继承自 receiptItem.receiveFactory
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    // 客户，继承自 receiptItem.customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // 款式，继承自 receiptItem.style
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    // 大货订单，继承自 receiptItem.bulkOrder
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    // 合同，继承自 receipt.contract
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    // 往来账户，继承自 contract.company
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // 币种，继承自 contract.currency
    @Column(name = "currency", length = 20)
    private String currency;

    // 税率，继承自 contract.taxRate
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    // 物料颜色，继承自 material.color
    @Column(name = "material_color", length = 100)
    private String materialColor;

    // 物料颜色（英），继承自 material.colorEn
    @Column(name = "material_color_en", length = 100)
    private String materialColorEn;

    // 物料分类，继承自 material.category
    @Enumerated(EnumType.STRING)
    @Column(name = "material_category", length = 20)
    private MaterialCategory materialCategory;

    // 合同编号，继承自 contract.no
    @Convert(converter = OrderNoJpaConverter.class)
    @Column(name = "contract_no", length = 50)
    private OrderNo contractNo;

    // 出货日期，在成本生效时设置
    @Column(name = "ship_date")
    private LocalDate shipDate;

    // 消耗数量（基本单位）= 台帐数量 × 换算率
    @Column(name = "consume_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumeQty = BigDecimal.ZERO;

    // 台帐数量（采购单位），从 MaterialInboundLedger 台帐余额扣除
    @Column(name = "ledger_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal ledgerQty = BigDecimal.ZERO;

    // 换算率，继承自 material.conversionRate（默认值为 1）
    @Column(name = "conversion_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal conversionRate = BigDecimal.ONE;

    // 采购单位，继承自 material.purchaseUnit
    @Column(name = "purchase_unit", length = 50)
    private String purchaseUnit;

    // 基本单位，继承自 material.baseUnit
    @Column(name = "base_unit", length = 50)
    private String baseUnit;

    // 开票单价，继承自 receiptItem.invoiceUnitPrice
    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceUnitPrice = BigDecimal.ZERO;

    // 总成本额（原币）= 台帐数量 × 开票单价
    @Column(name = "consume_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumeAmount = BigDecimal.ZERO;

    // 总成本额（美元）= 总成本额 × 汇率（如果原币非美元）
    @Column(name = "consume_amount_usd", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal consumeAmountUsd = BigDecimal.ZERO;

    /**
     * 出运费用分摊明细集合
     * <p>
     * 物料出运产生的船务费用（海运费、报关费、港杂费等）分摊到本物料成本明细
     * </p>
     */
    @OneToMany(mappedBy = "materialCost", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BulkMaterialCostFreight> freightCosts = new ArrayList<>();

    /**
     * 计算出运费用汇总（美元）
     */
    public BigDecimal getTotalFreightCostUsd() {
        if (freightCosts == null || freightCosts.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return freightCosts.stream()
            .map(BulkMaterialCostFreight::getAllocatedAmountUsd)
            .filter(amount -> amount != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 公式：总成本额(原币) = 台帐数量 × 开票单价
    public void calculateAmount() {
        this.consumeAmount = NumberUtil.mul(this.ledgerQty, this.invoiceUnitPrice);
    }

}
