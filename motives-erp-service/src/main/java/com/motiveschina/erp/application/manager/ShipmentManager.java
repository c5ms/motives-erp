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
 * 出货成本管理器
 * <p>
 * 负责：出货成本计算（FIFO）、成本生效/撤销、成本汇总生成
 */
@Component
@RequiredArgsConstructor
public class ShipmentManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final BulkShipmentCostSummaryRepository summaryRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final MaterialCalculator materialCalculator;

    // ==================== 成本计算（FIFO） ====================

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
            return finalShipmentOut(scheduleId, materialCalculator.resolveMaterialIds(bulkMaterials, items));
        }

        Map<Long, BigDecimal> materialConsumption = materialCalculator.calculateMaterialConsumption(bulkMaterials, items);
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var entry : materialConsumption.entrySet()) {
            result.addAll(fifoOut(scheduleId, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    // ==================== 成本生效/撤销 ====================

    public void effectShipmentCost(List<BulkMaterialCost> materialCosts, LocalDate shipDate) {
        for (var cost : materialCosts) {
            var existing = transactionRepository.findByBulkMaterialCostId(cost.getId());
            AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

            cost.setShipDate(shipDate);

            var ledger = ledgerRepository.findByReceiptItemId(cost.getReceiptItem().getId()).orElse(null);
            if (ledger == null) continue;

            var transaction = MaterialLedgerTransaction.out(
                MaterialLedgerBizType.SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate);
            transaction.setLedger(ledger);
            transaction.setBulkMaterialCostId(cost.getId());
            transactionRepository.save(transaction);

            ledger.ledgerOut(MaterialLedgerBizType.SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate, cost.getId());
            ledgerRepository.save(ledger);
        }
    }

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
            var item = createSummaryItem(shipment, materialCostsByShipment, shippingDetailsByShipment);
            summary.addItem(item);
        }

        summary.calculateTotals();
        summaryRepository.save(summary);
    }

    public void deleteSummary(Long costId) {
        summaryRepository.deleteByShipmentCostId(costId);
    }

    // ==================== 私有方法（FIFO 算法） ====================

    private List<BulkMaterialCost> fifoOut(Long scheduleId, Long materialId, BigDecimal requiredConsumeQty) {
        var ledgers = findLedgersSorted(scheduleId, materialId);
        if (ledgers.isEmpty()) return List.of();

        var conversionRate = getConversionRate(ledgers);
        var remainingLedgerQty = NumberUtil.div(requiredConsumeQty, conversionRate);

        List<BulkMaterialCost> result = new ArrayList<>();
        for (var ledger : ledgers) {
            var availableQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableQty, BigDecimal.ZERO)) continue;

            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableQty);
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);
            result.add(createMaterialCost(ledger, deductConsumeQty, deductLedgerQty, conversionRate));

            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) break;
        }
        return result;
    }

    private List<BulkMaterialCost> finalShipmentOut(Long scheduleId, Set<Long> materialIds) {
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var materialId : materialIds) {
            var ledgers = findLedgers(scheduleId, materialId);
            if (ledgers.isEmpty()) continue;

            var conversionRate = getConversionRate(ledgers);
            for (var ledger : ledgers) {
                var ledgerQty = ledger.getBalanceQty();
                if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) continue;

                var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);
                result.add(createMaterialCost(ledger, consumeQty, ledgerQty, conversionRate));
            }
        }
        return result;
    }

    private BulkMaterialCost createMaterialCost(MaterialLedger ledger, BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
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

    private List<MaterialLedger> findLedgersSorted(Long scheduleId, Long materialId) {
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

    private BulkShipmentCostSummaryItem createSummaryItem(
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

        var fabricCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostUsd(fabricCostsUsd);

        var fabricCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.FABRIC)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setFabricCostRmb(fabricCostsRmb);

        var accessoryCostsUsd = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> !SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmountUsd() != null ? mc.getConsumeAmountUsd() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostUsd(accessoryCostsUsd);

        var accessoryCostsRmb = materialCosts.stream()
            .filter(mc -> mc.getMaterialCategory() == MaterialCategory.ACCESSORY)
            .filter(mc -> SystemConstants.isRmbCurrency(mc.getCurrency()))
            .map(mc -> mc.getConsumeAmount() != null ? mc.getConsumeAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        item.setAccessoryCostRmb(accessoryCostsRmb);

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
                NumberUtil.add(BigDecimal.ONE, BigDecimal.valueOf(0.13))));
        }

        generateCompanyCosts(item, materialCosts, shipment);

        item.calculateTotals();

        return item;
    }

    private void generateCompanyCosts(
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