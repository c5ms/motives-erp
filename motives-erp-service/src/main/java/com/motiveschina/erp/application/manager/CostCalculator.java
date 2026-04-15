package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.common.SystemConstants;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostDetail;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummary;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryCompanyCost.CostType;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryItem;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCostSummaryRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransaction;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransactionRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 成本计算器
 * <p>
 * 负责：成本计算（FIFO）、成本生效/撤销、成本汇总生成
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>消耗数量 = 台账数量 × 换算率</li>
 *   <li>成本金额 = 台账数量 × 开票单价</li>
 *   <li>FIFO：按结算日期排序，先入先出扣减台账余额</li>
 *   <li>末次出货：清空所有台账余额，不计消耗数量</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>添加出货单 → calculateMaterialCosts → BulkShipmentCostService.addShipments()</li>
 *   <li>成本生效 → applyShipmentCost → BulkShipmentCostService.submit()</li>
 *   <li>成本撤销 → revokeShipmentCost → BulkShipmentCostService.revoke()</li>
 *   <li>汇总生成 → generateSummary → BulkShipmentCostService.submit()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class CostCalculator {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final BulkShipmentCostSummaryRepository summaryRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final MaterialCalculator materialCalculator;


    // ==================== 成本计算（FIFO） ====================

    /**
     * 计算出货物料成本
     * <p>
     * 场景：添加出货单到成本单时，计算物料消耗成本
     * <br>
     * 流程：解析BOM物料 → 区分末次/普通出货 → FIFO计算成本明细
     * </p>
     *
     * <h3>业务规则</h3>
     * <ul>
     *   <li>末次出货：清空该排产所有台账余额，生成成本明细</li>
     *   <li>普通出货：按需求消耗数量，FIFO扣减台账余额</li>
     * </ul>
     */
    public List<BulkMaterialCost> calculateMaterialCosts(BulkShipment bulkShipment) {
        AssertionUtils.must(bulkShipment != null, "出货单不能为空");
        AssertionUtils.must(bulkShipment.getProductionSchedule() != null, "出货单未关联排产");

        var schedule = bulkShipment.getProductionSchedule();
        var items = bulkShipment.getItems();
        AssertionUtils.must(items != null && !items.isEmpty(), "出货明细不能为空");

        var bomId = schedule.getBulkOrder().getBom().getId();
        var bulkMaterials = bulkMaterialRepository.findByBomIdAndConfirmed(bomId);
        var scheduleId = schedule.getId();
        var isFinal = Boolean.TRUE.equals(bulkShipment.getIsFinal());

        if (isFinal) {
            return calculateFinalShipmentCosts(scheduleId, materialCalculator.resolveMaterialIds(bulkMaterials, items));
        }

        Map<Long, BigDecimal> materialConsumption = materialCalculator.calculateMaterialConsumption(bulkMaterials, items);
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var entry : materialConsumption.entrySet()) {
            result.addAll(calculateFifoCosts(scheduleId, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // ==================== 成本生效/撤销 ====================

    /**
     * 生效出货成本
     * <p>
     * 场景：成本单提交生效时，将物料成本写入台账
     * <br>
     * 流程：校验未重复生效 → 设置出货日期 → 台账出库登记 → 保存交易记录
     * </p>
     *
     * <h3>业务规则</h3>
     * <ul>
     *   <li>每条成本明细只能生效一次</li>
     *   <li>台账不存在时抛异常阻断（确保数据一致性）</li>
     * </ul>
     */
    public void applyShipmentCost(List<BulkMaterialCost> materialCosts, LocalDate shipDate) {
        for (var cost : materialCosts) {
            var existing = transactionRepository.findByBulkMaterialCostId(cost.getId());
            AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

            cost.setShipDate(shipDate);

            var ledger = ledgerRepository.findByReceiptItemId(cost.getReceiptItem().getId())
                .orElseThrow(() -> new IllegalStateException("台账不存在，无法生效成本: 收料明细ID=" + cost.getReceiptItem().getId()));

            var transaction = MaterialLedgerTransaction.out(
                MaterialLedgerBizType.SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate);
            transaction.setLedger(ledger);
            transaction.setBulkMaterialCostId(cost.getId());
            transactionRepository.save(transaction);

            ledger.ledgerOut(MaterialLedgerBizType.SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate, cost.getId());
            ledgerRepository.save(ledger);
        }
    }

    /**
     * 撤销出货成本
     * <p>
     * 场景：成本单撤销时，回退台账出库记录
     * <br>
     * 流程：查询交易记录 → 删除交易 → 重算台账余额
     * </p>
     */
    public void revokeShipmentCost(List<BulkMaterialCost> materialCosts) {
        for (var cost : materialCosts) {
            var transactions = transactionRepository.findByBulkMaterialCostId(cost.getId());
            for (var transaction : transactions) {
                var ledger = transaction.getLedger();
                transactionRepository.delete(transaction);

                ledger.getTransactions().removeIf(t -> t.getId().equals(transaction.getId()));
                ledger.recalculateBalance();
                ledgerRepository.save(ledger);
            }
        }
    }

    // ==================== 成本汇总 ====================

    /**
     * 生成成本汇总
     * <p>
     * 场景：成本单生效后，生成汇总报表用于利润分析
     * <br>
     * 流程：删除旧汇总 → 按出货单分组物料成本 → 生成汇总明细 → 计算总额
     * </p>
     */
    public void generateSummary(BulkShipmentCost cost) {
        AssertionUtils.must(cost != null, "成本单不能为空");

        var existing = summaryRepository.findByShipmentCostId(cost.getId());
        if (existing.isPresent()) {
            summaryRepository.delete(existing.get());
        }

        var summary = new BulkShipmentCostSummary();
        summary.setShipmentCost(cost);
        summary.setForeignExchangeAmount(cost.getForeignExchangeAmount() != null
            ? cost.getForeignExchangeAmount() : BigDecimal.ZERO);

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());

        var rateMap = cost.getRateMap();
        var cnyRate = rateMap.get(SystemConstants.CURRENCY_CNY);

        Map<Long, List<BulkMaterialCost>> materialCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment = cost.getShippingCostDetails().stream()
            .filter(d -> d.getBulkShipment() != null)
            .collect(Collectors.groupingBy(d -> d.getBulkShipment().getId()));

        for (var shipment : shipments) {
            var item = buildSummaryItem(shipment, materialCostsByShipment, shippingDetailsByShipment, cnyRate);
            item.setExchangeRate(cnyRate);
            summary.addItem(item);
        }

        summary.calculateTotals();
        summaryRepository.save(summary);
    }

    /**
     * 删除成本汇总
     * <p>
     * 场景：成本单撤销时，删除汇总报表
     * </p>
     */
    public void deleteSummary(Long costId) {
        summaryRepository.deleteByShipmentCostId(costId);
    }

    // ==================== 私有方法（FIFO 算法） ====================

    /**
     * FIFO成本计算
     * <p>
     * 规则：按结算日期升序，先入先出扣减台账余额
     * </p>
     */
    private List<BulkMaterialCost> calculateFifoCosts(Long scheduleId, Long materialId, BigDecimal requiredConsumeQty) {
        var ledgers = findLedgersSortedBySettlementDate(scheduleId, materialId);
        if (ledgers.isEmpty()) return List.of();

        var conversionRate = getConversionRate(ledgers);
        var remainingLedgerQty = NumberUtil.div(requiredConsumeQty, conversionRate);

        List<BulkMaterialCost> result = new ArrayList<>();
        for (var ledger : ledgers) {
            var availableQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableQty, BigDecimal.ZERO)) continue;

            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableQty);
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);
            result.add(buildMaterialCost(ledger, deductConsumeQty, deductLedgerQty, conversionRate));

            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) break;
        }
        return result;
    }

    /**
     * 末次出货成本计算
     * <p>
     * 规则：清空该排产所有台账余额，不计消耗数量约束
     * </p>
     */
    private List<BulkMaterialCost> calculateFinalShipmentCosts(Long scheduleId, Set<Long> materialIds) {
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var materialId : materialIds) {
            var ledgers = findLedgers(scheduleId, materialId);
            if (ledgers.isEmpty()) continue;

            var conversionRate = getConversionRate(ledgers);
            for (var ledger : ledgers) {
                var ledgerQty = ledger.getBalanceQty();
                if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) continue;

                var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);
                result.add(buildMaterialCost(ledger, consumeQty, ledgerQty, conversionRate));
            }
        }
        return result;
    }

    /**
     * 构建物料成本明细
     * <p>
     * 规则：从台账继承收料明细的所有业务属性
     * </p>
     */
    private BulkMaterialCost buildMaterialCost(MaterialLedger ledger, BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
        var receiptItem = ledger.getReceiptItem();
        var material = receiptItem.getMaterial();
        var receipt = receiptItem.getReceipt();
        var contract = receipt != null ? receipt.getContract() : null;

        var cost = new BulkMaterialCost();
        cost.setReceiptItem(receiptItem);
        cost.setReceipt(receipt);
        cost.setSettlement(receiptItem.getSettlement());
        cost.setProductionSchedule(receiptItem.getProductionSchedule());
        cost.setMaterial(material);
        cost.setSupplier(receiptItem.getSupplier());
        cost.setFactory(receiptItem.getReceiveFactory());
        cost.setCustomer(receiptItem.getCustomer());
        cost.setStyle(receiptItem.getStyle());
        cost.setBulkOrder(receiptItem.getBulkOrder());
        cost.setContract(contract);
        cost.setCompany(contract != null ? contract.getCompany() : null);
        cost.setCurrency(contract != null ? contract.getCurrency() : null);
        cost.setTaxRate(contract != null ? contract.getTaxRate() : null);

        cost.setMaterialColor(material != null ? material.getColor() : null);
        cost.setMaterialColorEn(material != null ? material.getColorEn() : null);
        cost.setMaterialCategory(material != null ? material.getCategory() : null);
        cost.setContractNo(contract != null ? contract.getNo() : null);

        cost.setConversionRate(conversionRate);
        cost.setPurchaseUnit(material != null ? material.getPurchaseUnit() : null);
        cost.setBaseUnit(material != null ? material.getBaseUnit() : null);
        cost.setConsumeQty(consumeQty);
        cost.setLedgerQty(ledgerQty);
        cost.setInvoiceUnitPrice(receiptItem.getInvoiceUnitPrice());
        cost.calculateAmount();

        return cost;
    }

    private List<MaterialLedger> findLedgers(Long scheduleId, Long materialId) {
        return ledgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
            scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialLedger> findLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(
                ledger -> ledger.getSettlement().getSettlementDate(),
                Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private BigDecimal getConversionRate(List<MaterialLedger> ledgers) {
        if (ledgers.isEmpty()) return BigDecimal.ONE;
        var material = ledgers.get(0).getMaterial();
        return material != null && material.getConversionRate() != null
            ? material.getConversionRate()
            : BigDecimal.ONE;
    }

    // ==================== 私有方法（汇总计算） ====================

    /**
     * 构建汇总明细项
     * <p>
     * 规则：按出货单归集物料成本、船务费用，计算面料/辅料/加工费
     * </p>
     */
    private BulkShipmentCostSummaryItem buildSummaryItem(
        BulkShipment shipment,
        Map<Long, List<BulkMaterialCost>> materialCostsByShipment,
        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment,
        BigDecimal cnyRate
    ) {
        var item = new BulkShipmentCostSummaryItem();
        item.setShipment(shipment);
        item.setInvoiceNo(shipment.getInvoiceNo());

        var order = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getBulkOrder() : null;
        if (order != null) {
            var po = order.getPo() != null ? order.getPo().toString() : "";
            var poItem = order.getPoItem() != null ? order.getPoItem().toString() : "";
            item.setOrderPo(String.join("-", po, poItem).replaceAll("-+$", ""));
        }

        item.setShipDate(shipment.getShipDate());
        item.setShipQuantity(shipment.getShipQuantity());
        item.setCommissionCost1Usd(shipment.getCommissionCost1Usd() != null
            ? shipment.getCommissionCost1Usd() : BigDecimal.ZERO);
        item.setCommissionCost2Usd(shipment.getCommissionCost2Usd() != null
            ? shipment.getCommissionCost2Usd() : BigDecimal.ZERO);

        var materialCosts = materialCostsByShipment.getOrDefault(shipment.getId(), List.of());

        var rate = cnyRate;

        var fabricMaterialCosts = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .toList();

        BigDecimal fabricCostOriginalTotal = BigDecimal.ZERO;
        BigDecimal fabricCostOriginalWithoutTaxTotal = BigDecimal.ZERO;
        BigDecimal fabricCostUsdTotal = BigDecimal.ZERO;
        String fabricCurrency = null;

        for (var mc : fabricMaterialCosts) {
            var currency = mc.getCurrency();
            var amount = mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO;
            var taxRate = mc.getTaxRate() != null ? mc.getTaxRate() : BigDecimal.ZERO;
            var amountUsd = mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO;

            fabricCostOriginalTotal = fabricCostOriginalTotal.add(amount);
            if (fabricCurrency == null) fabricCurrency = currency;

            if (SystemConstants.isRmbCurrency(currency)) {
                BigDecimal amountWithoutTax;
                if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                    amountWithoutTax = amount.divide(divisor, 2, RoundingMode.HALF_UP);
                } else {
                    amountWithoutTax = amount;
                }
                fabricCostOriginalWithoutTaxTotal = fabricCostOriginalWithoutTaxTotal.add(amountWithoutTax);
            } else if (SystemConstants.CURRENCY_USD.equals(currency)) {
                fabricCostUsdTotal = fabricCostUsdTotal.add(amountUsd);
            } else {
                var costUsd = rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(rate, 2, RoundingMode.HALF_UP) : amountUsd;
                fabricCostUsdTotal = fabricCostUsdTotal.add(costUsd);
            }
        }

        item.setFabricCostOriginal(fabricCostOriginalTotal);
        item.setFabricCostOriginalWithoutTax(fabricCostOriginalWithoutTaxTotal);
        item.setFabricCostCurrency(fabricCurrency);
        item.setFabricCostUsd(fabricCostUsdTotal);
        item.setFabricCostRmb(SystemConstants.isRmbCurrency(fabricCurrency) ? fabricCostOriginalTotal : BigDecimal.ZERO);

        var accessoryMaterialCosts = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .toList();

        BigDecimal accessoryCostOriginalTotal = BigDecimal.ZERO;
        BigDecimal accessoryCostOriginalWithoutTaxTotal = BigDecimal.ZERO;
        BigDecimal accessoryCostUsdTotal = BigDecimal.ZERO;
        String accessoryCurrency = null;

        for (var mc : accessoryMaterialCosts) {
            var currency = mc.getCurrency();
            var amount = mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO;
            var taxRate = mc.getTaxRate() != null ? mc.getTaxRate() : BigDecimal.ZERO;
            var amountUsd = mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO;

            accessoryCostOriginalTotal = accessoryCostOriginalTotal.add(amount);
            if (accessoryCurrency == null) accessoryCurrency = currency;

            if (SystemConstants.isRmbCurrency(currency)) {
                BigDecimal amountWithoutTax;
                if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                    amountWithoutTax = amount.divide(divisor, 2, RoundingMode.HALF_UP);
                } else {
                    amountWithoutTax = amount;
                }
                accessoryCostOriginalWithoutTaxTotal = accessoryCostOriginalWithoutTaxTotal.add(amountWithoutTax);
            } else if (SystemConstants.CURRENCY_USD.equals(currency)) {
                accessoryCostUsdTotal = accessoryCostUsdTotal.add(amountUsd);
            } else {
                var costUsd = rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(rate, 2, RoundingMode.HALF_UP) : amountUsd;
                accessoryCostUsdTotal = accessoryCostUsdTotal.add(costUsd);
            }
        }

        item.setAccessoryCostOriginal(accessoryCostOriginalTotal);
        item.setAccessoryCostOriginalWithoutTax(accessoryCostOriginalWithoutTaxTotal);
        item.setAccessoryCostCurrency(accessoryCurrency);
        item.setAccessoryCostUsd(accessoryCostUsdTotal);
        item.setAccessoryCostRmb(SystemConstants.isRmbCurrency(accessoryCurrency) ? accessoryCostOriginalTotal : BigDecimal.ZERO);

        var processingCurrency = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getCurrency() : null;
        var processingCost = shipment.getProcessingCost() != null
            ? shipment.getProcessingCost() : BigDecimal.ZERO;

        item.setProcessingCostOriginal(processingCost);
        item.setProcessingCostCurrency(processingCurrency);

        if (SystemConstants.CURRENCY_USD.equals(processingCurrency)) {
            item.setProcessingCostRmb(BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(BigDecimal.ZERO);
            item.setProcessingCostOriginalWithoutTax(processingCost);
            item.setProcessingCostUsd(processingCost);
        } else if (SystemConstants.isRmbCurrency(processingCurrency)) {
            item.setProcessingCostRmb(processingCost);
            item.setProcessingCostWithTaxRmb(item.getProcessingCostRmb());
            var taxRate = shipment.getProductionSchedule() != null
                && shipment.getProductionSchedule().getContract() != null
                ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
            BigDecimal amountWithoutTax;
            if (taxRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                amountWithoutTax = processingCost.divide(divisor, 2, RoundingMode.HALF_UP);
            } else {
                amountWithoutTax = processingCost;
            }
            item.setProcessingCostOriginalWithoutTax(amountWithoutTax);
            item.setProcessingCostUsd(rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                ? amountWithoutTax.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        } else if (processingCurrency != null) {
            item.setProcessingCostRmb(BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(BigDecimal.ZERO);
            item.setProcessingCostOriginalWithoutTax(processingCost);
            item.setProcessingCostUsd(rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                ? processingCost.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        } else {
            item.setProcessingCostRmb(BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(BigDecimal.ZERO);
            item.setProcessingCostOriginalWithoutTax(BigDecimal.ZERO);
            item.setProcessingCostUsd(BigDecimal.ZERO);
        }

        buildCompanyCosts(item, materialCosts, shipment, rate, shippingDetailsByShipment);

        item.calculateTotals();

        return item;
    }

    /**
     * 构建公司成本明细
     * <p>
     * 规则：按公司分组物料成本，区分面料/辅料/加工费/出运费用
     * 人民币扣税转USD，非人民币直接转USD
     * </p>
     */
    private void buildCompanyCosts(
        BulkShipmentCostSummaryItem item,
        List<BulkMaterialCost> materialCosts,
        BulkShipment shipment,
        BigDecimal rate,
        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment
    ) {
        Map<Long, List<BulkMaterialCost>> byCompany = materialCosts.stream()
            .filter(mc -> mc.getCompany() != null)
            .collect(Collectors.groupingBy(mc -> mc.getCompany().getId()));

        for (var entry : byCompany.entrySet()) {
            var company = entry.getValue().stream()
                .findFirst()
                .map(BulkMaterialCost::getCompany)
                .orElse(null);
            if (company == null) continue;

            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();

            var fabricCosts = entry.getValue().stream()
                .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
                .toList();

            var totalFabricAmount = fabricCosts.stream()
                .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (!fabricCosts.isEmpty() && totalFabricAmount.compareTo(BigDecimal.ZERO) > 0) {
                var firstMc = fabricCosts.get(0);
                var currency = firstMc.getCurrency();
                var taxRate = firstMc.getTaxRate() != null ? firstMc.getTaxRate() : BigDecimal.ZERO;
                BigDecimal totalFabricAmountUsd = calculateAmountUsd(totalFabricAmount, currency, taxRate, rate);

                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.FABRIC);
                cost.setAmount(totalFabricAmount);
                cost.setAmountUsd(totalFabricAmountUsd);
                cost.setCurrency(currency);
                item.addCompanyCost(cost);
            }

            var accessoryCosts = entry.getValue().stream()
                .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
                .toList();

            var totalAccessoryAmount = accessoryCosts.stream()
                .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (!accessoryCosts.isEmpty() && totalAccessoryAmount.compareTo(BigDecimal.ZERO) > 0) {
                var firstMc = accessoryCosts.get(0);
                var currency = firstMc.getCurrency();
                var taxRate = firstMc.getTaxRate() != null ? firstMc.getTaxRate() : BigDecimal.ZERO;
                BigDecimal totalAccessoryAmountUsd = calculateAmountUsd(totalAccessoryAmount, currency, taxRate, rate);

                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.ACCESSORY);
                cost.setAmount(totalAccessoryAmount);
                cost.setAmountUsd(totalAccessoryAmountUsd);
                cost.setCurrency(currency);
                item.addCompanyCost(cost);
            }
        }

        if (shipment.getSettlementCompany() != null && shipment.getProcessingCost() != null) {
            var company = shipment.getSettlementCompany();
            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();
            var currency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;
            var processingTaxRate = shipment.getProductionSchedule() != null
                && shipment.getProductionSchedule().getContract() != null
                ? shipment.getProductionSchedule().getContract().getTaxRate() : BigDecimal.ZERO;
            var amount = shipment.getProcessingCost();
            BigDecimal amountUsd = calculateAmountUsd(amount, currency, processingTaxRate, rate);

            var cost = new BulkShipmentCostSummaryCompanyCost();
            cost.setCompany(company);
            cost.setCompanyName(companyName);
            cost.setCostType(CostType.PROCESSING);
            cost.setAmount(amount);
            cost.setAmountUsd(amountUsd);
            cost.setCurrency(currency);
            item.addCompanyCost(cost);
        }

        var shippingDetails = shippingDetailsByShipment.getOrDefault(shipment.getId(), List.of());
        Map<Long, List<BulkShipmentCostDetail>> shippingByPayer = shippingDetails.stream()
            .filter(d -> d.getPayer() != null)
            .collect(Collectors.groupingBy(d -> d.getPayer().getId()));

        for (var payerEntry : shippingByPayer.entrySet()) {
            var payer = payerEntry.getValue().stream()
                .findFirst()
                .map(BulkShipmentCostDetail::getPayer)
                .orElse(null);
            if (payer == null) continue;

            var payerName = payer.getShortName() != null ? payer.getShortName() : payer.getName();
            var totalShippingUsd = payerEntry.getValue().stream()
                .map(d -> d.getShippingCostUsd() != null ? d.getShippingCostUsd() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            var cost = new BulkShipmentCostSummaryCompanyCost();
            cost.setCompany(payer);
            cost.setCompanyName(payerName);
            cost.setCostType(CostType.SHIPPING);
            cost.setAmount(totalShippingUsd);
            cost.setAmountUsd(totalShippingUsd);
            cost.setCurrency(SystemConstants.CURRENCY_USD);
            item.addCompanyCost(cost);
        }
    }

    private BigDecimal calculateAmountUsd(BigDecimal amount, String currency, BigDecimal taxRate, BigDecimal rate) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        if (SystemConstants.CURRENCY_USD.equals(currency)) {
            return amount;
        }

        if (SystemConstants.isRmbCurrency(currency)) {
            BigDecimal amountWithoutTax;
            if (taxRate != null && taxRate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal divisor = BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
                amountWithoutTax = amount.divide(divisor, 2, RoundingMode.HALF_UP);
            } else {
                amountWithoutTax = amount;
            }
            return rate != null && rate.compareTo(BigDecimal.ZERO) > 0
                ? amountWithoutTax.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        }

        return rate != null && rate.compareTo(BigDecimal.ZERO) > 0
            ? amount.divide(rate, 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
    }
}
