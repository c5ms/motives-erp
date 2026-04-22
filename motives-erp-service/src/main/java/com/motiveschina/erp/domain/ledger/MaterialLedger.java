package com.motiveschina.erp.domain.ledger;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.material.Material;
import com.motiveschina.erp.domain.sys.partner.Customer;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.style.Style;
import com.motiveschina.erp.framework.core.AbstractDomainRoot;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "material_ledger")
public class MaterialLedger extends AbstractDomainRoot {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id", unique = true)
    private MaterialPurchaseReceiptItem receiptItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_id")
    private MaterialPurchaseReceipt receipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id")
    private MaterialPurchaseSettlement settlement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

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
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    @Column(name = "delivery_booking_id")
    private Long deliveryBookingId;

    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    @Column(name = "material_shipment_id")
    private Long materialShipmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    @Column(name = "is_overseas")
    private Boolean isOverseas;

    @Column(name = "contract_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal contractUnitPrice;

    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceUnitPrice;

    @Column(name = "currency", length = 20)
    private String currency;

    @Column(name = "in_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inQty = BigDecimal.ZERO;

    @Column(name = "in_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inAmount = BigDecimal.ZERO;

    @Column(name = "out_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outQty = BigDecimal.ZERO;

    @Column(name = "out_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outAmount = BigDecimal.ZERO;

    @Column(name = "balance_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceQty = BigDecimal.ZERO;

    @Column(name = "balance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceAmount = BigDecimal.ZERO;

    @Column(name = "invoice_nos", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<String> invoiceNos = Lists.newArrayList();

    @Column(name = "invoiced_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_status", length = 20)
    private MaterialPurchaseReceiptInvoiceStatus invoiceStatus;

    @Column(name = "markup_coefficient_id")
    private Long markupCoefficientId;

    @Column(name = "adjusted_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal adjustedUnitPrice;

    @OneToMany(mappedBy = "ledger", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialLedgerTransaction> transactions = new ArrayList<>();

    public void syncFromReceiptItem(MaterialPurchaseReceiptItem item) {
        AssertionUtils.must(item != null, "收料批次不能为空");
        this.receiptItem = item;
        this.receipt = item.getReceipt();
        this.settlement = item.getSettlement();
        this.productionSchedule = item.getProductionSchedule();
        this.material = item.getMaterial();
        this.supplier = item.getSupplier();
        this.factory = item.getReceiveFactory();
        this.customer = item.getCustomer();
        this.style = item.getStyle();
        this.bulkOrder = item.getBulkOrder();
        this.settledUnitPrice = item.getSettledUnitPrice();
        this.contractUnitPrice = item.getContractUnitPrice();
        this.invoiceUnitPrice = item.getInvoiceUnitPrice();
        this.currency = item.getReceipt() != null && item.getReceipt().getContract() != null 
            ? item.getReceipt().getContract().getCurrency() 
            : null;
        this.contract = item.getReceipt() != null ? item.getReceipt().getContract() : null;

        var contract = this.contract;
        if (contract != null && contract.getCompany() != null) {
            this.buyer = contract.getCompany();
            this.isOverseas = Boolean.FALSE;
        }
    }

    public void addTransaction(MaterialLedgerTransaction tx) {
        tx.setLedger(this);
        this.transactions.add(tx);
    }

    public void ledgerIn(MaterialLedgerBizType bizType, BigDecimal qty,
            BigDecimal amount, LocalDate businessDate, MaterialPurchaseReceiptItem item) {
        var tx = MaterialLedgerTransaction.in(bizType, qty, amount, businessDate);
        tx.setReceiptItem(item);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    public void ledgerOut(MaterialLedgerBizType bizType, BigDecimal qty,
            BigDecimal amount, LocalDate businessDate, Long bulkMaterialCostId) {
        var tx = MaterialLedgerTransaction.out(bizType, qty, amount, businessDate);
        tx.setBulkMaterialCostId(bulkMaterialCostId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    /**
     * 出库登记（物料出运同步）
     * <p>
     * 场景：采购结算台账同步出运台账时，添加出库记录
     * </p>
     */
    public void ledgerOutForShipmentSync(MaterialLedgerBizType bizType, BigDecimal qty,
            BigDecimal amount, LocalDate businessDate, Long materialShipmentId) {
        var tx = MaterialLedgerTransaction.out(bizType, qty, amount, businessDate);
        tx.setMaterialShipmentId(materialShipmentId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    public void recalculateBalance() {
        var totalInQty = BigDecimal.ZERO;
        var totalInAmount = BigDecimal.ZERO;
        var totalOutQty = BigDecimal.ZERO;
        var totalOutAmount = BigDecimal.ZERO;

        for (var tx : this.transactions) {
            if (tx.getDirection() == MaterialLedgerDirection.IN) {
                totalInQty = NumberUtil.add(totalInQty, tx.getChangeQty());
                totalInAmount = NumberUtil.add(totalInAmount, tx.getAmount());
            } else {
                totalOutQty = NumberUtil.add(totalOutQty, tx.getChangeQty());
                totalOutAmount = NumberUtil.add(totalOutAmount, tx.getAmount());
            }
        }

        this.inQty = totalInQty;
        this.inAmount = totalInAmount;
        this.outQty = totalOutQty;
        this.outAmount = totalOutAmount;
        this.balanceQty = NumberUtil.sub(totalInQty, totalOutQty);
        this.balanceAmount = NumberUtil.sub(totalInAmount, totalOutAmount);
    }

    public void ledgerShipment(MaterialLedgerBizType bizType, BigDecimal qty,
            BigDecimal amount, LocalDate businessDate, Long deliveryBookingId, Long deliveryRequestId, Long materialShipmentId) {
        var tx = MaterialLedgerTransaction.in(bizType, qty, amount, businessDate);
        tx.setDeliveryBookingId(deliveryBookingId);
        tx.setDeliveryRequestId(deliveryRequestId);
        tx.setMaterialShipmentId(materialShipmentId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    public void removeTransactionsByMaterialShipmentId(Long materialShipmentId) {
        this.transactions.removeIf(tx -> 
            tx.getDirection() == MaterialLedgerDirection.OUT 
            && tx.getMaterialShipmentId() != null 
            && tx.getMaterialShipmentId().equals(materialShipmentId));
        this.recalculateBalance();
    }
}