package com.motiveschina.erp.application.manager.support;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkFreightCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.core.model.FeeType;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedger;
import com.motiveschina.erp.domain.core.model.CostType;
import com.motiveschina.erp.domain.financial.material.MaterialInboundLedgerTransaction;
import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyLedgerTransaction;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.core.model.*;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.Supplier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 财务成本计算器：统一处理所有成本账的构建
 * <p>
 * ========== 成本类型映射表 ==========
 * <p>
 * | 成本类型                    | 是否需要聚合 | 分组维度                                | 输出成本类型                  |
 * |----------------------------|------------|----------------------------------------|------------------------------|
 * | BulkMaterialCost           | ✅ 是       | Shipment + Company + Supplier + Currency + Category | FABRIC_RAW / ACCESSORY_RAW   |
 * | BulkShipmentCost     | ✅ 是       | Shipment + Payer + FeeType + Currency  | SHIPPING (GoodType=BULK)     |
 * | BulkFreightCost    | ✅ 是       | Shipment + Payer + FeeTypeCate + Currency | SHIPPING (GoodType=MATERIAL) |
 * | MaterialIntercompanyLedgerTx| ✅ 是      | Shipment + Buyer + MaterialCategory + Currency | FABRIC_MARKUP / ACCESSORY_MARKUP |
 * | ProcessingCost             | ❌ 否       | -                                      | PROCESSING_RAW               |
 * | TaxCost                    | ❌ 否       | -                                      | TAX                          |
 * | CommissionCost             | ❌ 否       | -                                      | COMMISSION                   |
 * | OtherFee                   | ❌ 否       | -                                      | INSPECTION / OTHER           |
 * <p>
 * ========== 分层设计 ==========
 * <p>
 * 第一层：聚合成本（需要分组维度）
 * - 使用聚合对象（Aggregate），实时累加
 * - 分组维度增加 Shipment，确保每个 Shipment 独立 ledger
 * - build 时转换为 Ledger
 * - add 方法入参：成本对象
 * <p>
 * 第二层：非聚合成本（不需要分组维度）
 * - 直接创建 Ledger 并添加到列表
 * - build 时直接返回列表
 * - add 方法入参：shipment
 * <p>
 * ========== USD 转换逻辑 ==========
 * <p>
 * 公式：不含税金额 = 含税金额 / (1 + 税率)
 * 公式：USD金额 = 不含税金额 / 汇率
 */
public class FinancialCostCalculator {

    private final ExchangeRateList exchangeRateList;
    private final LocalDate costDate;
    private final Company tariffBearer;
    private final Company commissionBearer;

    // ========== 第一层：聚合成本（需要分组）==========
    private final List<MaterialCostAggregate> materialCostAggregates = new ArrayList<>();
    private final List<ShippingCostAggregate> shippingCostAggregates = new ArrayList<>();
    private final List<IntercompanyMarkupAggregate> markupAggregates = new ArrayList<>();

    // ========== 第二层：非聚合成本（不需要分组）==========
    private final List<ShipmentCostLedger> processingLedgers = new ArrayList<>();
    private final List<ShipmentCostLedger> taxLedgers = new ArrayList<>();
    private final List<ShipmentCostLedger> commissionLedgers = new ArrayList<>();
    private final List<ShipmentCostLedger> otherFeeLedgers = new ArrayList<>();

    public FinancialCostCalculator(ExchangeRateList exchangeRateList, LocalDate costDate, Company tariffBearer, Company commissionBearer) {
        this.exchangeRateList = exchangeRateList;
        this.costDate = costDate;
        this.tariffBearer = tariffBearer;
        this.commissionBearer = commissionBearer;
    }

    // ========== 聚合成本：add 方法 ==========

    /**
     * 添加物料成本台账交易（从台账出账记录统计物料成本）
     * <p>
     * 场景：成本单生效时，从 MaterialInboundLedgerTransaction 统计物料消耗成本
     * <br>
     * 规则：归属主体为 ledger.company
     * <br>
     * 规则：交易对手为 ledger.supplier
     * <br>
     * 规则：币种为 ledger.currency
     * <br>
     * 规则：物料类别为 ledger.material.category
     * <br>
     * 公式：金额 = transaction.amount
     * </p>
     */
    public void addInboundLedgerTransaction(BulkShipment shipment, MaterialInboundLedgerTransaction tx) {
        if (shipment == null
            || tx.getLedger() == null
            || tx.getLedger().getPurchaseOrder().getCompany() == null
            || tx.getLedger().getCurrency() == null
            || tx.getLedger().getMaterial() == null
            || tx.getLedger().getMaterial().getCategory() == null) {
            return;
        }

        var aggregate = findMaterialCostAggregate(shipment, tx.getLedger().getPurchaseOrder().getCompany(), tx.getLedger().getSupplier(), tx.getLedger().getCurrency(), tx.getLedger().getMaterial().getCategory());

        var amount = tx.getAmount() != null ? tx.getAmount() : BigDecimal.ZERO;
        var taxRate = tx.getLedger().getPurchaseOrder() != null
                      && tx.getLedger().getPurchaseOrder().getTaxRate() != null
            ? tx.getLedger().getPurchaseOrder().getTaxRate()
            : BigDecimal.ZERO;

        aggregate.add(amount, taxRate);

    }

    public void addInboundLedgerTransactions(BulkShipment shipment, List<MaterialInboundLedgerTransaction> transactions) {
        if (transactions != null) transactions.forEach(tx -> addInboundLedgerTransaction(shipment, tx));
    }

    public void addShippingDetail(BulkShipment shipment, BulkShipmentCost detail) {
        if (shipment == null
            || detail.getPayer() == null
            || detail.getFeeType() == null
            || detail.getCurrency() == null) {
            return;
        }

        var feeTypegory = detail.getFeeType();
        var aggregate = findShippingCostAggregate(shippingCostAggregates, shipment, detail.getPayer(), feeTypegory, detail.getCurrency(), GoodType.BULK, detail.getForwarder());

        var originalAmount = detail.getShippingCostOriginal() != null ? detail.getShippingCostOriginal() : BigDecimal.ZERO;
        var amountUsd = detail.getShippingCostUsd() != null ? detail.getShippingCostUsd() : BigDecimal.ZERO;

        aggregate.add(originalAmount, amountUsd);

    }

    public void addShippingDetails(BulkShipment shipment, List<BulkShipmentCost> details) {
        if (details != null) details.forEach(detail -> addShippingDetail(shipment, detail));
    }

    public void addFreightCost(BulkShipment shipment, BulkFreightCost freight) {
        if (shipment == null
            || freight.getPayer() == null
            || freight.getFeeType() == null
            || freight.getCurrency() == null) {
            return;
        }

        var aggregate = findShippingCostAggregate(shippingCostAggregates, shipment, freight.getPayer(), freight.getFeeType(), freight.getCurrency(), GoodType.MATERIAL, freight.getForwarder());

        var originalAmount = freight.getAllocatedAmountOriginal() != null ? freight.getAllocatedAmountOriginal() : BigDecimal.ZERO;
        var amountUsd = freight.getAllocatedAmountUsd() != null ? freight.getAllocatedAmountUsd() : BigDecimal.ZERO;

        aggregate.add(originalAmount, amountUsd);

    }

    public void addFreightCosts(BulkShipment shipment, List<BulkFreightCost> costs) {
        if (costs != null) costs.forEach(freight -> addFreightCost(shipment, freight));
    }

    public void addIntercompanyTransaction(BulkShipment shipment, MaterialIntercompanyLedgerTransaction tx) {
        if (tx.getLedger() == null
            || tx.getLedger().getBuyer() == null
            || tx.getLedger().getSeller() == null
            || tx.getLedger().getMaterial() == null
            || tx.getLedger().getMaterial().getCategory() == null
            || tx.getLedger().getCurrency() == null) {
            return;
        }

        var aggregate = findIntercompanyMarkupAggregate(shipment, tx.getLedger().getBuyer(), tx.getLedger().getSeller(), tx.getLedger().getMaterial().getCategory(), tx.getLedger().getCurrency());

        var markupAmount = tx.getMarkupAmount() != null ? tx.getMarkupAmount() : BigDecimal.ZERO;

        aggregate.add(markupAmount);

    }

    public void addIntercompanyTransactions(BulkShipment shipment, List<MaterialIntercompanyLedgerTransaction> transactions) {
        if (transactions != null) transactions.forEach(tx -> addIntercompanyTransaction(shipment, tx));
    }

    // ========== 非聚合成本：add 方法 ==========

    /**
     * 添加加工费成本
     * <p>
     * 场景：出货单存在加工费时生成
     * <br>
     * 规则：归属主体为 shipment.settlementCompany
     * <br>
     * 规则：交易对手为 shipment.paymentFactory（工厂）
     * <br>
     * 公式：USD金额 = 人民币扣税转USD
     * <br>
     * 规则：ownerType = COMPANY
     * </p>
     */
    public void addProcessingCost(BulkShipment shipment) {
        // 规则：加工费不存在则跳过
        if (shipment.getSettlementCompany() == null || shipment.getProcessingCost() == null) {
            return;
        }

        var company = shipment.getSettlementCompany();
        var currency = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getCurrency() : null;
        var taxRate = shipment.getProductionSchedule() != null
                      && shipment.getProductionSchedule().getContract() != null
            ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
        var amount = shipment.getProcessingCost();
        var paymentFactory = shipment.getPaymentFactory();

        var region = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getRegion()
            : Region.DOMESTIC;
        var ledger = region == Region.DOMESTIC
            ? ShipmentCostLedger.ofDomestic()
            : ShipmentCostLedger.ofOverseas();

        ledger.setShipment(shipment);
        ledger.setOwnerCompany(company);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerRegion(company.getRegion());
        ledger.setCounterpartyFactory(paymentFactory);
        ledger.setCounterpartyType(paymentFactory != null ? CounterpartyType.FACTORY : null);
        ledger.setCostType(CostType.PROCESSING_RAW);
        ledger.setGoodType(GoodType.BULK);
        ledger.setAmount(Money.of(currency, amount));
        ledger.setUsdRate(exchangeRateList.require(currency));
        ledger.setTaxRate(Money.isRmb(currency) ? taxRate : BigDecimal.ZERO);
        ledger.calculateAmounts();
        ledger.setCostDate(costDate);

        processingLedgers.add(ledger);

    }

    /**
     * 添加税金成本
     * <p>
     * 场景：出货单存在分摊税金时生成
     * <br>
     * 规则：allocatedTaxCostUsd 存在才生成税金成本账
     * <br>
     * 规则：归属主体为配置的关税承担方
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：币种为 USD
     * </p>
     */
    public void addTaxCost(BulkShipment shipment) {
        if (shipment.getAllocatedTaxCostUsd() == null || NumberUtil.isLessOrEqual(shipment.getAllocatedTaxCostUsd(), BigDecimal.ZERO)) {
            return;
        }

        var company = tariffBearer;
        var amountUsd = shipment.getAllocatedTaxCostUsd();

        var region = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getRegion()
            : Region.DOMESTIC;
        var ledger = region == Region.DOMESTIC
            ? ShipmentCostLedger.ofDomestic()
            : ShipmentCostLedger.ofOverseas();

        ledger.setShipment(shipment);
        ledger.setOwnerCompany(company);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerRegion(company.getRegion());
        ledger.setCostType(CostType.TAX);
        ledger.setGoodType(GoodType.BULK);
        ledger.setAmount(Money.of(Money.USD, amountUsd));
        ledger.setUsdRate(BigDecimal.ONE);
        ledger.setTaxRate(BigDecimal.ZERO);
        ledger.calculateAmounts();
        ledger.setCostDate(costDate);

        taxLedgers.add(ledger);

    }

    /**
     * 添加佣金成本
     * <p>
     * 场景：出货单存在分摊佣金时生成
     * <br>
     * 规则：commissionCost1Usd/commissionCost2Usd 存在才生成佣金成本账
     * <br>
     * 规则：归属主体为配置的佣金承担方
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：币种为 USD
     * </p>
     */
    public void addCommissionCosts(BulkShipment shipment) {
        var company = commissionBearer;

        var region = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getRegion()
            : Region.DOMESTIC;

        var commission1Amount = shipment.getCommissionCost1Usd();
        if (NumberUtil.isGreater(commission1Amount, BigDecimal.ZERO)) {
            var ledger = region == Region.DOMESTIC
                ? ShipmentCostLedger.ofDomestic()
                : ShipmentCostLedger.ofOverseas();

            ledger.setShipment(shipment);
            ledger.setOwnerCompany(company);
            ledger.setOwnerType(OwnerType.COMPANY);
            ledger.setOwnerRegion(company.getRegion());
            ledger.setCostType(CostType.COMMISSION1);
            ledger.setGoodType(GoodType.BULK);
            ledger.setAmount(Money.of(Money.USD, commission1Amount));
            ledger.setUsdRate(BigDecimal.ONE);
            ledger.setTaxRate(BigDecimal.ZERO);
            ledger.calculateAmounts();
            ledger.setCostDate(costDate);

            commissionLedgers.add(ledger);
        }

        var commission2Amount = shipment.getCommissionCost2Usd();
        if (NumberUtil.isGreater(commission2Amount, BigDecimal.ZERO)) {
            var ledger = region == Region.DOMESTIC
                ? ShipmentCostLedger.ofDomestic()
                : ShipmentCostLedger.ofOverseas();

            ledger.setShipment(shipment);
            ledger.setOwnerCompany(company);
            ledger.setOwnerType(OwnerType.COMPANY);
            ledger.setOwnerRegion(company.getRegion());
            ledger.setCostType(CostType.COMMISSION2);
            ledger.setGoodType(GoodType.BULK);
            ledger.setAmount(Money.of(Money.USD, commission2Amount));
            ledger.setUsdRate(BigDecimal.ONE);
            ledger.setTaxRate(BigDecimal.ZERO);
            ledger.calculateAmounts();
            ledger.setCostDate(costDate);

            commissionLedgers.add(ledger);
        }

    }

    /**
     * 添加其他费用成本（入参为 OtherFee 对象）
     * <p>
     * 场景：成本单关联的 OtherFee 存在时生成
     * <br>
     * 规则：costType = OTHER（财务科目大类）
     * <br>
     * 规则：feeType = otherFee.getFeeType()（二次归类，记录具体费用类型）
     * <br>
     * 规则：归属主体为 payerCompany
     * <br>
     * 规则：ownerType = COMPANY
     * <br>
     * 规则：OtherFee 不关联 shipment，shipment 为 null
     * </p>
     */
    public void addOtherFee(OtherFee otherFee) {
        // 规则：付款公司不存在则跳过
        if (otherFee.getPayerCompany() == null) {
            return;
        }
        // 规则：金额不存在或为零则跳过
        if (otherFee.getAmount() == null || NumberUtil.isLessOrEqual(otherFee.getAmount(), BigDecimal.ZERO)) {
            return;
        }

        var payerCompany = otherFee.getPayerCompany();
        var currency = otherFee.getCurrency() != null ? otherFee.getCurrency() : Money.USD;

        var productionRegion = payerCompany.getIsOverseas() ? Region.OVERSEAS : Region.DOMESTIC;

        var ledger = productionRegion == Region.DOMESTIC ? ShipmentCostLedger.ofDomestic() : ShipmentCostLedger.ofOverseas();

        // 规则：costType = OTHER（财务科目大类）
        ledger.setShipment(null);
        ledger.setOwnerCompany(payerCompany);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerRegion(payerCompany.getRegion());
        ledger.setCostType(CostType.OTHER);
        ledger.setGoodType(GoodType.BULK);
        ledger.setAmount(Money.of(currency, otherFee.getAmount()));
        ledger.setUsdRate(exchangeRateList.require(currency));
        ledger.setTaxRate(BigDecimal.ZERO);
        ledger.calculateAmounts();
        ledger.setCostDate(costDate);
        setCounterpartyFromOtherFee(ledger, otherFee);

        otherFeeLedgers.add(ledger);

    }

    public void addOtherFees(List<OtherFee> otherFees) {
        if (otherFees != null) otherFees.forEach(this::addOtherFee);
    }

    // ========== 输出：build 方法 ==========

    /**
     * 输出所有成本账
     * <p>
     * 流程：合并聚合成本（第一层） + 非聚合成本（第二层）
     * </p>
     */
    public List<ShipmentCostLedger> buildAllLedgers() {
        var ledgers = new ArrayList<ShipmentCostLedger>();

        // 第一层：聚合成本
        ledgers.addAll(buildMaterialCostLedgers());
        ledgers.addAll(buildShippingCostLedgers());
        ledgers.addAll(buildIntercompanyMarkupLedgers());

        // 第二层：非聚合成本
        ledgers.addAll(processingLedgers);
        ledgers.addAll(taxLedgers);
        ledgers.addAll(commissionLedgers);
        ledgers.addAll(otherFeeLedgers);

        return ledgers;
    }

    // ========== 聚合成本：find 方法 ==========

    private MaterialCostAggregate findMaterialCostAggregate(BulkShipment shipment, Company company, Supplier supplier, String currency, MaterialCategory category) {
        return materialCostAggregates.stream()
            .filter(agg -> agg.matches(shipment, company, supplier, currency, category))
            .findFirst()
            .orElseGet(() -> {
                var newAggregate = new MaterialCostAggregate(shipment, company, supplier, currency, category);
                materialCostAggregates.add(newAggregate);
                return newAggregate;
            });
    }

    private ShippingCostAggregate findShippingCostAggregate(List<ShippingCostAggregate> aggregates, BulkShipment shipment, Company payer, FeeType feeType, String currency, GoodType goodType, Forwarder forwarder) {
        return aggregates.stream()
            .filter(agg -> agg.matches(shipment, payer, feeType, currency, goodType, forwarder))
            .findFirst()
            .orElseGet(() -> {
                var newAggregate = new ShippingCostAggregate(shipment, payer, feeType, currency, goodType, forwarder);
                aggregates.add(newAggregate);
                return newAggregate;
            });
    }

    private IntercompanyMarkupAggregate findIntercompanyMarkupAggregate(BulkShipment shipment, Company buyer, Company seller, MaterialCategory category, String currency) {
        return markupAggregates.stream()
            .filter(agg -> agg.matches(shipment, buyer, seller, category, currency))
            .findFirst()
            .orElseGet(() -> {
                var newAggregate = new IntercompanyMarkupAggregate(shipment, buyer, seller, category, currency);
                markupAggregates.add(newAggregate);
                return newAggregate;
            });
    }

    // ========== 聚合成本：build 方法 ==========

    private List<ShipmentCostLedger> buildMaterialCostLedgers() {
        return materialCostAggregates.stream()
            .filter(MaterialCostAggregate::hasAmount)
            .map(agg -> {
                var region = agg.shipment.getProductionSchedule() != null
                    ? agg.shipment.getProductionSchedule().getRegion()
                    : Region.DOMESTIC;
                var ledger = region == Region.DOMESTIC
                    ? ShipmentCostLedger.ofDomestic()
                    : ShipmentCostLedger.ofOverseas();

                ledger.setShipment(agg.shipment);
                ledger.setOwnerCompany(agg.company);
                ledger.setOwnerType(OwnerType.COMPANY);
                ledger.setOwnerRegion(agg.company.getRegion());
                ledger.setCounterpartySupplier(agg.supplier);
                ledger.setCounterpartyType(agg.supplier != null ? CounterpartyType.SUPPLIER : null);
                ledger.setCostType(agg.category == MaterialCategory.FABRIC
                    ? CostType.FABRIC_RAW
                    : CostType.ACCESSORY_RAW);
                ledger.setGoodType(GoodType.BULK);
                ledger.setAmount(Money.of(agg.currency, agg.totalAmount));
                ledger.setUsdRate(exchangeRateList.require(agg.currency));
                ledger.setTaxRate(agg.taxRate != null ? agg.taxRate : BigDecimal.ZERO);  // 从聚合类获取税率
                ledger.calculateAmounts();
                ledger.setCostDate(costDate);

                return ledger;
            })
            .toList();
    }

    private List<ShipmentCostLedger> buildShippingCostLedgers() {
        return shippingCostAggregates.stream()
            .filter(ShippingCostAggregate::hasAmount)
            .map(this::buildShippingLedger)
            .toList();
    }

    private ShipmentCostLedger buildShippingLedger(ShippingCostAggregate agg) {
        var region = agg.shipment.getProductionSchedule() != null
            ? agg.shipment.getProductionSchedule().getRegion()
            : Region.DOMESTIC;
        var ledger = region == Region.DOMESTIC
            ? ShipmentCostLedger.ofDomestic()
            : ShipmentCostLedger.ofOverseas();

        ledger.setShipment(agg.shipment);
        ledger.setOwnerCompany(agg.payer);
        ledger.setOwnerType(OwnerType.COMPANY);
        ledger.setOwnerRegion(agg.payer.getRegion());
        ledger.setCounterpartyType(CounterpartyType.FORWARDER);
        ledger.setCounterpartyForwarder(agg.forwarder);
        ledger.setIncoterms(parseIncoterms(agg.shipment.getIncoterms()));
        ledger.setCostType(agg.feeType.getCostType());
        ledger.setFeeType(agg.feeType);
        ledger.setGoodType(agg.goodType);
        ledger.setAmount(Money.of(agg.currency, agg.originalAmount));
        ledger.setUsdRate(exchangeRateList.require(agg.currency));
        ledger.setTaxRate(BigDecimal.ZERO);
        ledger.calculateAmounts();
        ledger.setCostDate(costDate);

        return ledger;
    }

    private List<ShipmentCostLedger> buildIntercompanyMarkupLedgers() {
        return markupAggregates.stream()
            .filter(IntercompanyMarkupAggregate::hasAmount)
            .map(agg -> {
                var region = agg.shipment.getProductionSchedule() != null
                    ? agg.shipment.getProductionSchedule().getRegion()
                    : Region.DOMESTIC;
                var ledger = region == Region.DOMESTIC
                    ? ShipmentCostLedger.ofDomestic()
                    : ShipmentCostLedger.ofOverseas();

                ledger.setShipment(agg.shipment);
                ledger.setOwnerCompany(agg.buyer);
                ledger.setOwnerType(OwnerType.COMPANY);
                ledger.setOwnerRegion(agg.buyer.getRegion());
                ledger.setCounterpartyType(CounterpartyType.COMPANY);
                ledger.setCounterpartyCompany(agg.seller);
                ledger.setCostType(agg.category == MaterialCategory.FABRIC
                    ? CostType.FABRIC_MARKUP
                    : CostType.ACCESSORY_MARKUP);
                ledger.setGoodType(GoodType.MATERIAL);
                ledger.setAmount(Money.of(agg.currency, agg.markupAmount));
                ledger.setIsInternal(true);
                ledger.setUsdRate(exchangeRateList.require(agg.currency));
                ledger.setTaxRate(BigDecimal.ZERO);
                ledger.calculateAmounts();
                ledger.setCostDate(costDate);

                return ledger;
            })
            .toList();
    }

    // ========== 计算方法 ==========

    // ========== 聚合对象：内部类 ==========

    /**
     * 物料成本聚合对象
     * <p>
     * 分组维度：Shipment + Company + Supplier + Currency + MaterialCategory
     * 输出成本类型：FABRIC_RAW 或 ACCESSORY_RAW（根据 MaterialCategory 推断）
     */
    private static class MaterialCostAggregate {

        // ========== 分组维度 ==========
        final BulkShipment shipment;    // 出货单
        final Company company;          // 归属主体
        final Supplier supplier;        // 供应商
        final String currency;          // 币种
        final MaterialCategory category;  // 物料类别

        // ========== 聚合数据 ==========
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal taxRate;

        MaterialCostAggregate(BulkShipment shipment, Company company, Supplier supplier, String currency, MaterialCategory category) {
            this.shipment = shipment;
            this.company = company;
            this.supplier = supplier;
            this.currency = currency;
            this.category = category;
        }

        /**
         * 分组匹配：判断是否属于同一分组
         */
        boolean matches(BulkShipment shipment, Company company, Supplier supplier, String currency, MaterialCategory category) {
            return Objects.equals(this.shipment, shipment)
                   && Objects.equals(this.company, company)
                   && Objects.equals(this.supplier, supplier)
                   && Objects.equals(this.currency, currency)
                   && this.category == category;
        }

        /**
         * 聚合计算：累加金额
         * <p>
         * 公式：总金额 = Σ(金额)
         * <br>
         * 规则：税率取第一个非空值
         * </p>
         */
        void add(BigDecimal amount,  BigDecimal taxRate) {
            // 公式：总金额 = Σ(金额)
            this.totalAmount = this.totalAmount.add(amount);
            // 规则：税率取第一个非空值
            if (this.taxRate == null && taxRate != null) {
                this.taxRate = taxRate;
            }
        }

        boolean hasAmount() {
            return NumberUtil.isGreater(totalAmount, BigDecimal.ZERO);
        }
    }

    /**
     * 船务费聚合对象
     * <p>
     * 分组维度：Shipment + Payer + FeeType + Currency + Forwarder
     * 输出成本类型：SHIPPING（GoodType 由创建时指定）
     */
    private static class ShippingCostAggregate {

        // ========== 分组维度 ==========
        final BulkShipment shipment;    // 出货单
        final Company payer;            // 付款方
        final FeeType feeType;  // 费用类型
        final String currency;          // 币种
        final GoodType goodType;    // 货物类型（BULK 或 MATERIAL）
        final Forwarder forwarder;      // 货代

        // ========== 聚合数据 ==========
        BigDecimal originalAmount = BigDecimal.ZERO;
        BigDecimal amountUsd = BigDecimal.ZERO;

        ShippingCostAggregate(BulkShipment shipment, Company payer, FeeType feeType, String currency, GoodType goodType, Forwarder forwarder) {
            this.shipment = shipment;
            this.payer = payer;
            this.feeType = feeType;
            this.currency = currency;
            this.goodType = goodType;
            this.forwarder = forwarder;
        }

        /**
         * 分组匹配：判断是否属于同一分组
         */
        boolean matches(BulkShipment shipment, Company payer, FeeType feeType, String currency, GoodType goodType, Forwarder forwarder) {
            return Objects.equals(this.shipment, shipment)
                   && Objects.equals(this.payer, payer)
                   && Objects.equals(this.feeType, feeType)
                   && Objects.equals(this.currency, currency)
                   && this.goodType == goodType
                   && Objects.equals(this.forwarder, forwarder);
        }

        /**
         * 聚合计算：累加金额
         * <p>
         * 公式：原币金额 = Σ(原币金额)
         * <br>
         * 公式：USD金额 = Σ(USD金额)
         * </p>
         */
        void add(BigDecimal originalAmount, BigDecimal amountUsd) {
            // 公式：原币金额 = Σ(原币金额)
            this.originalAmount = this.originalAmount.add(originalAmount);
            // 公式：USD金额 = Σ(USD金额)
            this.amountUsd = this.amountUsd.add(amountUsd);
        }

        boolean hasAmount() {
            return NumberUtil.isGreater(originalAmount, BigDecimal.ZERO) || NumberUtil.isGreater(amountUsd, BigDecimal.ZERO);
        }
    }

    /**
     * 内部加价聚合对象
     * <p>
     * 分组维度：Shipment + Buyer + Seller + MaterialCategory + Currency
     * 输出成本类型：FABRIC_MARKUP 或 ACCESSORY_MARKUP（根据 MaterialCategory 推断）
     */
    private static class IntercompanyMarkupAggregate {

        // ========== 分组维度 ==========
        final BulkShipment shipment;    // 出货单
        final Company buyer;            // 买方（国外主体）
        final Company seller;           // 卖方（国内主体）
        final MaterialCategory category;  // 物料类别
        final String currency;          // 币种

        // ========== 聚合数据 ==========
        BigDecimal markupAmount = BigDecimal.ZERO;

        IntercompanyMarkupAggregate(BulkShipment shipment, Company buyer, Company seller, MaterialCategory category, String currency) {
            this.shipment = shipment;
            this.buyer = buyer;
            this.seller = seller;
            this.category = category;
            this.currency = currency;
        }

        /**
         * 分组匹配：判断是否属于同一分组
         */
        boolean matches(BulkShipment shipment, Company buyer, Company seller, MaterialCategory category, String currency) {
            return Objects.equals(this.shipment, shipment)
                   && Objects.equals(this.buyer, buyer)
                   && Objects.equals(this.seller, seller)
                   && this.category == category
                   && Objects.equals(this.currency, currency);
        }

        /**
         * 聚合计算：累加金额
         * <p>
         * 公式：加价金额 = Σ(加价金额)
         * </p>
         */
        void add(BigDecimal markupAmount) {
            // 公式：加价金额 = Σ(加价金额)
            this.markupAmount = this.markupAmount.add(markupAmount);
        }

        boolean hasAmount() {
            return NumberUtil.isGreater(markupAmount, BigDecimal.ZERO);
        }
    }

    // ========== 辅助方法 ==========

    /**
     * 解析贸易条款（兼容字符串和枚举）
     * <p>
     * 规则：BulkShipment.incoterms 是 String 类型，需转换为 Incoterms 枚举
     * <br>
     * 规则：无法解析时返回 null
     * </p>
     */
    private Incoterms parseIncoterms(String incotermsStr) {
        if (incotermsStr == null) return null;
        try {
            return Incoterms.valueOf(incotermsStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * 设置交易对手信息（从 OtherFee 提取）
     * <p>
     * 规则：根据 payeeType 设置对应交易对手类型和实体
     * <br>
     * 映射：SUPPLIER→SUPPLIER, FACTORY→FACTORY, FORWARDER→LOGISTICS, THIRD_COMPANY→OTHER
     * <br>
     * 规则：CUSTOMER 暂不处理（业务确认不使用）
     * </p>
     */
    private void setCounterpartyFromOtherFee(ShipmentCostLedger ledger, OtherFee otherFee) {
        if (otherFee.getPayeeType() == null) return;

        switch (otherFee.getPayeeType()) {
            case SUPPLIER -> {
                ledger.setCounterpartyType(CounterpartyType.SUPPLIER);
                ledger.setCounterpartySupplier(otherFee.getSupplier());
            }
            case FACTORY -> {
                ledger.setCounterpartyType(CounterpartyType.FACTORY);
                ledger.setCounterpartyFactory(otherFee.getFactory());
            }
            case FORWARDER -> {
                ledger.setCounterpartyType(CounterpartyType.FORWARDER);
                ledger.setCounterpartyForwarder(otherFee.getForwarder());
            }
            case THIRD_COMPANY -> {
                ledger.setCounterpartyType(CounterpartyType.OTHER);
                ledger.setCounterpartyThirdCompany(otherFee.getThirdPartyCompany());
            }
            case CUSTOMER -> {
                // 暂不处理：业务确认不使用
            }
        }
    }
}
