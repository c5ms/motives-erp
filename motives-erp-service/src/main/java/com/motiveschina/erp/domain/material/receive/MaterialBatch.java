package com.motiveschina.erp.domain.material.receive;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkBom;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.bulk.vas.VasBom;
import com.motiveschina.erp.domain.bulk.vas.VasBomItem;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.production.material.ProductionMaterialRequest;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrderEntry;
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

@Entity
@Table(name = "material_batch")
@Getter
@Setter
@FieldNameConstants
public class MaterialBatch extends AbstractDomainRoot {

    // submit时反向关联 一个收料批次只能出运1次 利润账生成时直接获取Shipment
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_shipment_id")
    private MaterialShipment materialShipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_receipt_id")
    private MaterialReceipt materialReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_entry_id")
    private PurchaseOrderEntry purchaseOrderEntry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_settlement_id")
    private PurchaseSettlement purchaseSettlement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_material_request_id")
    private ProductionMaterialRequest productionMaterialRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receive_factory_id")
    private Factory receiveFactory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_id")
    private VasBom vasBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vas_bom_item_id")
    private VasBomItem vasBomItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_bom_id")
    private BulkBom bulkBom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_material_id")
    private BulkMaterial bulkMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    @Column(name = "expected_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE, nullable = false)
    private BigDecimal expectedQty;

    @Column(name = "receive_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal receiveQty;

    @Column(name = "settled_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledQty;

    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    @Column(name = "settled_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledAmount;

    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.INVOICE_UNIT_PRICE_SCALE)
    private BigDecimal invoiceUnitPrice;

    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice = BigDecimal.ZERO;

    @Column(name = "purchase_currency", length = 10)
    private String purchaseCurrency;

    @Column(name = "purchase_tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseTaxRate;

    @Column(name = "purchase_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal purchaseUnitPrice;

    @Column(name = "settlement_remark", length = 200)
    private String settlementRemark;

    // 已对应发票金额
    @Column(name = "invoiced_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    // 开票进度：未开票、部分开票、全部开票
    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_progress", length = 20)
    private InvoiceProgress invoiceProgress = InvoiceProgress.NONE;

    // 出运进度
    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_progress", length = 20)
    private ShipmentProgress shipmentProgress = ShipmentProgress.NONE;

    // 报关进度
    @Enumerated(EnumType.STRING)
    @Column(name = "customs_progress", length = 20)
    private CustomsProgress customsProgress = CustomsProgress.NONE;

    @Enumerated(EnumType.STRING)
    @Column(name = "settlement_progress", length = 20)
    private SettlementProgress settlementProgress = SettlementProgress.PENDING;

    // 入库状态
    @Enumerated(EnumType.STRING)
    @Column(name = "receive_status", length = 20)
    private MaterialReceiveStatus receiveStatus = MaterialReceiveStatus.PENDING;

    @Column(name = "remark", length = 500)
    private String remark;

    @Column(name = "total_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal totalFeeAmount = BigDecimal.ZERO;

    // 费用分摊金额
    @Column(name = "allocated_fee_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal allocatedFeeAmount = BigDecimal.ZERO;

    public void tidy() {
        if (receiveQty == null) {
            receiveQty = BigDecimal.ZERO;
        }

        // 公式：总结算金额 = 结算金额 + 扣补款 + 费用分摊
        BigDecimal totalSettledAmount = NumberUtil.add(this.settledAmount, this.totalFeeAmount, this.allocatedFeeAmount);

        if (settledQty != null && settledQty.compareTo(BigDecimal.ZERO) > 0 && totalSettledAmount != null) {
            // 公式：开票单价 = 总结算金额 / 结算数量（基本单位单价）
            this.invoiceUnitPrice = totalSettledAmount.divide(settledQty, DomainConstants.INVOICE_UNIT_PRICE_SCALE, java.math.RoundingMode.DOWN);
        } else {
            this.invoiceUnitPrice = null;
        }
    }

    public void settle(BigDecimal settledQty, BigDecimal settledUnitPrice, BigDecimal totalFeeAmount, String settlementRemark) {
        this.settledQty = settledQty;
        this.settledUnitPrice = settledUnitPrice;
        this.totalFeeAmount = totalFeeAmount != null ? totalFeeAmount : BigDecimal.ZERO;
        this.settlementRemark = settlementRemark;
        // 公式：结算金额 = 结算数量 × 结算单价（基本单位单价）
        this.settledAmount = NumberUtil.mul(settledQty, settledUnitPrice);
        tidy();
    }



}
