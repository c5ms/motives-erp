package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransaction;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransactionRepository;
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

@Component
@RequiredArgsConstructor
public class ShipmentCostManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialCalculator materialCalculator;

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

    // 同一 materialId 在不同台帐中换算率一致
    private BigDecimal getConversionRate(List<MaterialLedger> ledgers) {
        if (ledgers.isEmpty()) return BigDecimal.ONE;
        var material = ledgers.get(0).getMaterial();
        return material != null && material.getConversionRate() != null
            ? material.getConversionRate()
            : BigDecimal.ONE;
    }
}
