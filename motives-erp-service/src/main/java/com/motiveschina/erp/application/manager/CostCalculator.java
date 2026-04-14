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

        Map<Long, List<BulkMaterialCost>> materialCostsByShipment = cost.getMaterialCosts().stream()
            .filter(mc -> mc.getBulkShipment() != null)
            .collect(Collectors.groupingBy(mc -> mc.getBulkShipment().getId()));

        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment = cost.getShippingCostDetails().stream()
            .filter(d -> d.getBulkShipment() != null)
            .collect(Collectors.groupingBy(d -> d.getBulkShipment().getId()));

        for (var shipment : shipments) {
            var item = buildSummaryItem(shipment, materialCostsByShipment, shippingDetailsByShipment);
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
        Map<Long, List<BulkShipmentCostDetail>> shippingDetailsByShipment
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

        var materialCosts = materialCostsByShipment.getOrDefault(shipment.getId(), List.of());

        // 面料成本USD：非RMB币种的面料
        var fabricCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostUsd(fabricCostsUsd);

        // 面料成本RMB：RMB币种的面料
        var fabricCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostRmb(fabricCostsRmb);

        // 辅料成本USD：非RMB币种的辅料
        var accessoryCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostUsd(accessoryCostsUsd);

        // 辅料成本RMB：RMB币种的辅料
        var accessoryCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostRmb(accessoryCostsRmb);

        // 加工费：按币种区分USD/RMB，RMB含税价需加税
        var processingCurrency = shipment.getProductionSchedule() != null
            ? shipment.getProductionSchedule().getCurrency() : null;

        if (!SystemConstants.isRmbCurrency(processingCurrency)) {
            item.setProcessingCostUsd(shipment.getProcessingCostUsd() != null
                ? shipment.getProcessingCostUsd() : BigDecimal.ZERO);
            item.setProcessingCostRmb(BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(BigDecimal.ZERO);
        } else {
            item.setProcessingCostUsd(BigDecimal.ZERO);
            item.setProcessingCostRmb(shipment.getProcessingCost() != null
                ? shipment.getProcessingCost() : BigDecimal.ZERO);
            item.setProcessingCostWithTaxRmb(NumberUtil.mul(item.getProcessingCostRmb(),
                NumberUtil.add(BigDecimal.ONE, DomainConstants.DEFAULT_TAX_RATE)));
        }

        buildCompanyCosts(item, materialCosts, shipment);

        item.calculateTotals();

        return item;
    }

    /**
     * 构建公司成本明细
     * <p>
     * 规则：按公司分组物料成本，区分面料/辅料/加工费
     * </p>
     */
    private void buildCompanyCosts(
        BulkShipmentCostSummaryItem item,
        List<BulkMaterialCost> materialCosts,
        BulkShipment shipment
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

            for (var mc : fabricCosts) {
                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.FABRIC);
                cost.setAmount(mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO);
                cost.setAmountUsd(mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO);
                cost.setCurrency(mc.getCurrency());
                item.addCompanyCost(cost);
            }

            var accessoryCosts = entry.getValue().stream()
                .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
                .toList();

            for (var mc : accessoryCosts) {
                var cost = new BulkShipmentCostSummaryCompanyCost();
                cost.setCompany(company);
                cost.setCompanyName(companyName);
                cost.setCostType(CostType.ACCESSORY);
                cost.setAmount(mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO);
                cost.setAmountUsd(mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO);
                cost.setCurrency(mc.getCurrency());
                item.addCompanyCost(cost);
            }
        }

        if (shipment.getSettlementCompany() != null && shipment.getProcessingCost() != null) {
            var company = shipment.getSettlementCompany();
            var companyName = company.getShortName() != null
                ? company.getShortName() : company.getName();
            var currency = shipment.getProductionSchedule() != null
                ? shipment.getProductionSchedule().getCurrency() : null;

            var cost = new BulkShipmentCostSummaryCompanyCost();
            cost.setCompany(company);
            cost.setCompanyName(companyName);
            cost.setCostType(CostType.PROCESSING);
            cost.setAmount(shipment.getProcessingCost());
            cost.setAmountUsd(shipment.getProcessingCostUsd() != null
                ? shipment.getProcessingCostUsd() : BigDecimal.ZERO);
            cost.setCurrency(currency);
            item.addCompanyCost(cost);
        }
    }
}