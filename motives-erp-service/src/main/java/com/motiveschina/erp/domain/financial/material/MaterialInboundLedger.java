package com.motiveschina.erp.domain.financial.material;

import cn.hutool.core.util.NumberUtil;
import com.google.common.collect.Lists;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.InvoiceProgress;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.material.receive.MaterialBatch;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.purchase.order.PurchaseOrder;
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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 物料成本台账
 * <p>
 * 业务定位：国内主体采购物料的成本台账
 * <br>
 * 场景：国内主体向供应商采购物料后，结算生效时生成
 * <br>
 * 用途：记录国内主体的物料购入成本，用于统计国内主体的采购成本
 * </p>
 */
@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "material_inbound_ledger")
public class MaterialInboundLedger extends AbstractDomainRoot {

    // ====== 关联实体 ======

    /**
     * 收料批次，来源：收料单明细，用途：台账与收料批次一一对应
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_batch_id", unique = true)
    private MaterialBatch materialBatch;

    /**
     * 收料单，来源：收料单，用途：台账归属收料单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_receipt_id")
    private MaterialReceipt materialReceipt;

    /**
     * 结算单，来源：采购结算单，用途：台账归属结算单，结算生效时生成台账
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_settlement_id")
    private PurchaseSettlement purchaseSettlement;

    /**
     * 生产计划，来源：收料批次，用途：台账归属生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    /**
     * 物料，来源：收料批次，用途：台账归属物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * 供应商，来源：收料批次，用途：台账归属供应商
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    /**
     * 收料工厂，来源：收料批次，用途：台账归属收料工厂
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factory_id")
    private Factory factory;

    /**
     * 客户，来源：收料批次，用途：台账归属客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款式，来源：收料批次，用途：台账归属款式
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "style_id")
    private Style style;

    /**
     * 大货订单，来源：收料批次，用途：台账归属大货订单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_order_id")
    private BulkOrder bulkOrder;

    /**
     * 采购单，来源：收料单，用途：台账归属采购单
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder purchaseOrder;

    // ====== 价格字段 ======

    /**
     * 结算单价，来源：采购结算单，用途：结算时确认的单价
     */
    @Column(name = "settled_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal settledUnitPrice;

    /**
     * 开票单价，来源：采购结算单，公式：(结算金额 + 费用金额) / 结算数量，用途：真实成本价，用于统计物料真实成本
     */
    @Column(name = "invoice_unit_price", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoiceUnitPrice;

    /**
     * 币种，来源：采购单，用途：台账币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 税率，来源：采购合同，用途：去税计算、一步读取
     */
    @Column(name = "tax_rate", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal taxRate = BigDecimal.ZERO;

    // ====== 入账字段 ======

    /**
     * 入账数量，来源：结算单，用途：采购成本入账数量
     */
    @Column(name = "in_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inQty = BigDecimal.ZERO;

    /**
     * 入账金额（去税），公式：入账数量 × 开票单价 ÷ (1 + taxRate)，用途：采购成本入账金额
     */
    @Column(name = "in_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inAmount = BigDecimal.ZERO;

    // ====== 出账字段 ======

    /**
     * 出账数量，用途：内部调拨出账（转移至MaterialIntercompanyLedger）或大货消耗
     */
    @Column(name = "out_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outQty = BigDecimal.ZERO;

    /**
     * 出账金额（去税），公式：出账数量 × 开票单价 ÷ (1 + taxRate)，用途：出账金额
     */
    @Column(name = "out_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outAmount = BigDecimal.ZERO;

    // ====== 结余字段 ======

    /**
     * 结余数量，公式：入账数量 - 出账数量，用途：当前库存数量
     */
    @Column(name = "balance_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceQty = BigDecimal.ZERO;

    /**
     * 结余金额，公式：入账金额 - 出账金额，用途：当前库存金额
     */
    @Column(name = "balance_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceAmount = BigDecimal.ZERO;

    // ====== 发票字段 ======

    /**
     * 发票号列表，来源：发票登记，用途：台账关联发票
     */
    @Column(name = "invoice_nos", columnDefinition = "JSON")
    @Type(JsonType.class)
    private List<String> invoiceNos = Lists.newArrayList();

    /**
     * 已开票金额，来源：发票登记，用途：台账已开票金额
     */
    @Column(name = "invoiced_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal invoicedAmount = BigDecimal.ZERO;

    /**
     * 开票状态，来源：发票登记，用途：台账开票状态（未开票、部分开票、全部开票）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_status", length = 20)
    private InvoiceProgress invoiceStatus;

    @OneToMany(mappedBy = "ledger", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialInboundLedgerTransaction> transactions = new ArrayList<>();

    public void syncFromMaterialBatch(MaterialBatch item) {
        AssertionUtils.must(item != null, "收料批次不能为空");
        this.materialReceipt = item.getMaterialReceipt();
        this.materialBatch = item;
        this.purchaseSettlement = item.getPurchaseSettlement();
        this.productionSchedule = item.getProductionSchedule();
        this.material = item.getMaterial();
        this.supplier = item.getSupplier();
        this.factory = item.getReceiveFactory();
        this.customer = item.getCustomer();
        this.style = item.getStyle();
        this.bulkOrder = item.getBulkOrder();
        this.settledUnitPrice = item.getSettledUnitPrice();
        this.invoiceUnitPrice = item.getInvoiceUnitPrice();
        this.currency = item.getMaterialReceipt() != null && item.getMaterialReceipt().getPurchaseOrder() != null
            ? item.getMaterialReceipt().getPurchaseOrder().getCurrency()
            : null;
        this.purchaseOrder = item.getMaterialReceipt() != null ? item.getMaterialReceipt().getPurchaseOrder() : null;
        this.taxRate = this.purchaseOrder != null ? this.purchaseOrder.getTaxRate() : BigDecimal.ZERO;
    }

    public void addTransaction(MaterialInboundLedgerTransaction tx) {
        tx.setLedger(this);
        this.transactions.add(tx);
    }

    public void ledgerIn(MaterialInboundBizType bizType, BigDecimal qty,
                         BigDecimal amount, LocalDate businessDate, MaterialBatch item) {
        var tx = MaterialInboundLedgerTransaction.in(bizType, qty, amount, businessDate);
        tx.setMaterialBatch(item);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    /**
     * 出账登记
     * <p>
     * 场景：内部调拨或大货消耗出账
     * <br>
     * 规则：出账金额由去税单价计算
     * <br>
     * 公式：出账金额（去税）= 出账数量 × 开票单价 ÷ (1 + taxRate/100)
     * </p>
     */
    public void ledgerOut(MaterialInboundBizType bizType, BigDecimal qty, LocalDate businessDate, Long bulkMaterialCostId, Long materialShipmentId) {
        var taxRate = NumberUtil.nullToZero(this.taxRate);
        var taxRateDecimal = taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
        var unitPriceExcludingTax = taxRate.compareTo(BigDecimal.ZERO) > 0
            ? NumberUtil.div(this.invoiceUnitPrice, BigDecimal.ONE.add(taxRateDecimal))
            : NumberUtil.nullToZero(this.invoiceUnitPrice);
        var amount = NumberUtil.mul(qty, unitPriceExcludingTax);
        var tx = MaterialInboundLedgerTransaction.out(bizType, qty, amount, businessDate);
        tx.setBulkMaterialCostId(bulkMaterialCostId);
        tx.setMaterialShipmentId(materialShipmentId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    /**
     * 撤销内部调拨出账
     * <p>
     * 场景：出运订舱撤回
     * <br>
     * 规则：指定物料出运才能撤销对应出账
     * </p>
     */
    public void cancelInternalTransferOut(Long materialShipmentId) {
        var targetTx = this.transactions.stream()
            .filter(tx -> tx.getBizType() == MaterialInboundBizType.INTERNAL_TRANSFER)
            .filter(tx -> tx.getDirection() == MaterialLedgerDirection.OUT)
            .filter(tx -> Objects.equals(tx.getMaterialShipmentId(), materialShipmentId))
            .findFirst()
            .orElse(null);
        if (targetTx != null) {
            this.transactions.remove(targetTx);
            this.recalculateBalance();
        }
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
}
