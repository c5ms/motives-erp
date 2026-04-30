package com.motiveschina.erp.domain.financial.material;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.order.BulkOrder;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.production.schedule.ProductionSchedule;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 物料内部交易台账
 * <p>
 * 业务定位：国内主体与国外主体之间的物料交易台账
 * <br>
 * 场景：国内主体将物料出口给国外主体时，结算生效且订舱已生效时生成
 * <br>
 * 用途：记录物料出口价格和成本价格，用于计算国内主体的物料出口毛利
 * <br>
 * 公式：物料出口毛利 = 出口金额(inTotalAmount) - 成本金额(inOriginalAmount)
 * <br>
 * 公式：成本金额 = 开票单价 × 出运数量
 * <br>
 * 公式：出口金额 = 报关单价 × 出运数量
 * <br>
 * 公式：加价金额 = 出口金额 - 成本金额
 * </p>
 */
@Getter
@Setter
@FieldNameConstants
@Entity
@Table(name = "material_intercompany_ledger")
public class MaterialIntercompanyLedger extends AbstractDomainRoot {

    // ====== 交易主体 ======

    /**
     * 卖方，来源：订舱单，用途：国内主体（出口方）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private Company seller;

    /**
     * 买方，来源：订舱单，用途：国外主体（进口方）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private Company buyer;

    // ====== 关联实体 ======

    /**
     * 物料，来源：出运明细，用途：台账归属物料
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    /**
     * 供应商，来源：出运明细，用途：台账归属供应商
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
     * 客户，来源：出运明细，用途：台账归属客户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    /**
     * 款式，来源：出运明细，用途：台账归属款式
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
     * 生产计划，来源：收料批次，用途：台账归属生产计划
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_schedule_id")
    private ProductionSchedule productionSchedule;

    /**
     * 采购合同，来源：出运明细，用途：台账归属采购合同
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private MaterialPurchaseContract contract;

    /**
     * 收料批次，来源：出运明细，用途：台账归属收料批次，用于获取开票单价（成本价）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receipt_item_id")
    private MaterialPurchaseReceiptItem receiptItem;

    /**
     * 出运委托ID，来源：出运明细，用途：台账归属出运委托
     */
    @Column(name = "delivery_request_id")
    private Long deliveryRequestId;

    /**
     * 物料出运ID，来源：出运明细，用途：台账归属物料出运
     */
    @Column(name = "material_shipment_id")
    private Long materialShipmentId;

    // ====== 入账字段 ======

    /**
     * 入账数量，来源：出运明细，用途：物料出口数量
     */
    @Column(name = "in_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inQty = BigDecimal.ZERO;

    /**
     * 成本金额，公式：开票单价 × 出运数量，用途：国内主体的物料购入成本
     */
    @Column(name = "in_original_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inOriginalAmount = BigDecimal.ZERO;

    /**
     * 加价金额，公式：(报关单价 - 开票单价) × 出运数量，用途：国内主体的物料出口毛利
     */
    @Column(name = "in_markup_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inMarkupAmount = BigDecimal.ZERO;

    /**
     * 出口金额，公式：报关单价 × 出运数量，用途：国外主体的物料采购成本
     */
    @Column(name = "in_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal inTotalAmount = BigDecimal.ZERO;

    // ====== 出账字段 ======

    /**
     * 出账数量，用途：物料进一步转移或消耗
     */
    @Column(name = "out_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outQty = BigDecimal.ZERO;

    /**
     * 出账成本金额，公式：出账数量 × (入账成本金额 / 入账数量)，用途：按比例分配成本
     */
    @Column(name = "out_original_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outOriginalAmount = BigDecimal.ZERO;

    /**
     * 出账加价金额，公式：出账数量 × (入账加价金额 / 入账数量)，用途：按比例分配加价
     */
    @Column(name = "out_markup_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outMarkupAmount = BigDecimal.ZERO;

    /**
     * 出账总金额，公式：出账成本金额 + 出账加价金额，用途：出账总金额
     */
    @Column(name = "out_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal outTotalAmount = BigDecimal.ZERO;

    // ====== 结余字段 ======

    /**
     * 结余数量，公式：入账数量 - 出账数量，用途：当前库存数量
     */
    @Column(name = "balance_qty", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceQty = BigDecimal.ZERO;

    /**
     * 结余成本金额，公式：入账成本金额 - 出账成本金额，用途：当前成本库存金额
     */
    @Column(name = "balance_original_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceOriginalAmount = BigDecimal.ZERO;

    /**
     * 结余加价金额，公式：入账加价金额 - 出账加价金额，用途：当前加价库存金额
     */
    @Column(name = "balance_markup_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceMarkupAmount = BigDecimal.ZERO;

    /**
     * 结余总金额，公式：入账总金额 - 出账总金额，用途：当前库存总金额
     */
    @Column(name = "balance_total_amount", precision = DomainConstants.DECIMAL_PRECISION, scale = DomainConstants.DECIMAL_SCALE)
    private BigDecimal balanceTotalAmount = BigDecimal.ZERO;

    // ====== 其他字段 ======

    /**
     * 币种，来源：订舱单或采购合同，用途：台账币种
     */
    @Column(name = "currency", length = 20)
    private String currency;

    /**
     * 交易日期，来源：结算单结算日期，用途：台账交易日期
     */
    @Column(name = "transfer_date")
    private LocalDate transferDate;

    @OneToMany(mappedBy = "ledger", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MaterialIntercompanyLedgerTransaction> transactions = new ArrayList<>();

    public void addTransaction(MaterialIntercompanyLedgerTransaction tx) {
        tx.setLedger(this);
        this.transactions.add(tx);
    }

    public void ledgerIn(MaterialIntercompanyBizType bizType, BigDecimal qty, BigDecimal originalAmount, BigDecimal markupAmount, LocalDate businessDate) {
        var tx = MaterialIntercompanyLedgerTransaction.in(bizType, qty, originalAmount, markupAmount, businessDate);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    public void ledgerOut(MaterialIntercompanyBizType bizType, BigDecimal qty, LocalDate businessDate, Long targetCompanyId, Long deliveryRequestId, Long materialShipmentId) {
        var inQtyValue = NumberUtil.nullToZero(this.inQty);
        var inOriginalValue = NumberUtil.nullToZero(this.inOriginalAmount);
        var inMarkupValue = NumberUtil.nullToZero(this.inMarkupAmount);

        // 规则：出账按比例分配成本/加价
        // 公式：outOriginalAmount = outQty × (inOriginalAmount / inQty)
        // 公式：outMarkupAmount = outQty × (inMarkupAmount / inQty)
        var originalRatio = inQtyValue.compareTo(BigDecimal.ZERO) > 0 ? inOriginalValue.divide(inQtyValue, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        var markupRatio = inQtyValue.compareTo(BigDecimal.ZERO) > 0 ? inMarkupValue.divide(inQtyValue, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        var outOriginalAmount = NumberUtil.mul(qty, originalRatio);
        var outMarkupAmount = NumberUtil.mul(qty, markupRatio);

        var tx = MaterialIntercompanyLedgerTransaction.out(bizType, qty, outOriginalAmount, outMarkupAmount, businessDate);
        tx.setTargetCompanyId(targetCompanyId);
        tx.setDeliveryRequestId(deliveryRequestId);
        tx.setMaterialShipmentId(materialShipmentId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    /**
     * 大货走货出账
     * <p>
     * 场景：成本单生效时，从买方台账扣减
     * <br>
     * 规则：按比例分配原成本和加价金额
     * <br>
     * 公式：outOriginalAmount = outQty × (balanceOriginalAmount / balanceQty)
     * <br>
     * 公式：outMarkupAmount = outQty × (balanceMarkupAmount / balanceQty)
     * <br>
     * 注意：加价金额不计入 BulkMaterialCost，只在本台账记录
     * </p>
     */
    public void ledgerOutForBulkShipment(BigDecimal qty, LocalDate businessDate, Long bulkMaterialCostId) {
        var balanceQtyValue = NumberUtil.nullToZero(this.balanceQty);
        var balanceOriginalValue = NumberUtil.nullToZero(this.balanceOriginalAmount);
        var balanceMarkupValue = NumberUtil.nullToZero(this.balanceMarkupAmount);

        var originalRatio = balanceQtyValue.compareTo(BigDecimal.ZERO) > 0
            ? balanceOriginalValue.divide(balanceQtyValue, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        var markupRatio = balanceQtyValue.compareTo(BigDecimal.ZERO) > 0
            ? balanceMarkupValue.divide(balanceQtyValue, DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        var outOriginalAmount = NumberUtil.mul(qty, originalRatio);
        var outMarkupAmount = NumberUtil.mul(qty, markupRatio);

        var tx = MaterialIntercompanyLedgerTransaction.out(
            MaterialIntercompanyBizType.BULK_SHIPMENT,
            qty,
            outOriginalAmount,
            outMarkupAmount,
            businessDate
        );
        tx.setBulkMaterialCostId(bulkMaterialCostId);
        this.addTransaction(tx);
        this.recalculateBalance();
    }

    public void recalculateBalance() {
        var totalInQty = BigDecimal.ZERO;
        var totalInOriginalAmount = BigDecimal.ZERO;
        var totalInMarkupAmount = BigDecimal.ZERO;
        var totalInTotalAmount = BigDecimal.ZERO;
        var totalOutQty = BigDecimal.ZERO;
        var totalOutOriginalAmount = BigDecimal.ZERO;
        var totalOutMarkupAmount = BigDecimal.ZERO;
        var totalOutTotalAmount = BigDecimal.ZERO;

        for (var tx : this.transactions) {
            if (tx.getDirection() == MaterialLedgerDirection.IN) {
                totalInQty = NumberUtil.add(totalInQty, tx.getQty());
                totalInOriginalAmount = NumberUtil.add(totalInOriginalAmount, tx.getOriginalAmount());
                totalInMarkupAmount = NumberUtil.add(totalInMarkupAmount, tx.getMarkupAmount());
                totalInTotalAmount = NumberUtil.add(totalInTotalAmount, tx.getTotalAmount());
            } else {
                totalOutQty = NumberUtil.add(totalOutQty, tx.getQty());
                totalOutOriginalAmount = NumberUtil.add(totalOutOriginalAmount, tx.getOriginalAmount());
                totalOutMarkupAmount = NumberUtil.add(totalOutMarkupAmount, tx.getMarkupAmount());
                totalOutTotalAmount = NumberUtil.add(totalOutTotalAmount, tx.getTotalAmount());
            }
        }

        this.inQty = totalInQty;
        this.inOriginalAmount = totalInOriginalAmount;
        this.inMarkupAmount = totalInMarkupAmount;
        this.inTotalAmount = totalInTotalAmount;
        this.outQty = totalOutQty;
        this.outOriginalAmount = totalOutOriginalAmount;
        this.outMarkupAmount = totalOutMarkupAmount;
        this.outTotalAmount = totalOutTotalAmount;
        this.balanceQty = NumberUtil.sub(totalInQty, totalOutQty);
        this.balanceOriginalAmount = NumberUtil.sub(totalInOriginalAmount, totalOutOriginalAmount);
        this.balanceMarkupAmount = NumberUtil.sub(totalInMarkupAmount, totalOutMarkupAmount);
        this.balanceTotalAmount = NumberUtil.sub(totalInTotalAmount, totalOutTotalAmount);
    }
}
