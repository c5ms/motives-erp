package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterial;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentItem;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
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

@Component
@RequiredArgsConstructor
public class ShipmentCostManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;

    public List<BulkMaterialCost> calculateMaterialCosts(
            BulkShipment bulkShipment,
            boolean isFinal) {

        AssertionUtils.must(bulkShipment != null, "出货单不能为空");
        AssertionUtils.must(bulkShipment.getProductionSchedule() != null, "出货单未关联排产");

        var schedule = bulkShipment.getProductionSchedule();
        var items = bulkShipment.getItems();

        AssertionUtils.must(items != null && !items.isEmpty(), "出货明细不能为空");

        var bulkMaterials = bulkMaterialRepository.findByBomIdAndConfirmed(
            schedule.getBulkOrder().getBom().getId());

        Map<Long, BigDecimal> materialConsumption = calculateMaterialConsumption(
            bulkMaterials, items);

        List<BulkMaterialCost> result = new ArrayList<>();

        for (var entry : materialConsumption.entrySet()) {
            var materialId = entry.getKey();
            var requiredQty = entry.getValue();

            var costs = isFinal
                ? finalShipmentOut(bulkShipment, schedule.getId(), materialId)
                : fifoOut(bulkShipment, schedule.getId(), materialId, requiredQty);

            result.addAll(costs);
        }

        return result;
    }

    private Map<Long, BigDecimal> calculateMaterialConsumption(
            List<BulkMaterial> bulkMaterials,
            List<BulkShipmentItem> items) {

        Map<Long, BigDecimal> result = new java.util.HashMap<>();

        for (var item : items) {
            var itemQty = item.getShipQuantity();
            if (itemQty == null || itemQty <= 0) continue;

            for (var material : bulkMaterials) {
                if (material.getMaterial() == null || material.getProductionConsumption() == null) continue;

                var consume = NumberUtil.mul(material.getProductionConsumption(), BigDecimal.valueOf(itemQty));
                result.merge(material.getMaterial().getId(), consume, BigDecimal::add);
            }
        }

        return result;
    }

    private List<BulkMaterialCost> fifoOut(
            BulkShipment bulkShipment,
            Long productionScheduleId,
            Long materialId,
            BigDecimal requiredConsumeQty) {

        var ledgers = ledgerRepository
            .findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
                productionScheduleId,
                materialId,
                BigDecimal.ZERO
            )
            .stream()
            .sorted(Comparator.comparing(
                ledger -> ledger.getSettlement().getSettlementDate(),
                Comparator.nullsLast(Comparator.naturalOrder())
            ))
            .toList();

        if (ledgers.isEmpty()) {
            return List.of();
        }

        var material = ledgers.get(0).getMaterial();
        var conversionRate = material != null && material.getConversionRate() != null
            ? material.getConversionRate()
            : BigDecimal.ONE;

        var requiredLedgerQty = NumberUtil.div(requiredConsumeQty, conversionRate);

        List<BulkMaterialCost> result = new ArrayList<>();
        BigDecimal remainingLedgerQty = requiredLedgerQty;

        for (var ledger : ledgers) {
            var availableLedgerQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableLedgerQty, BigDecimal.ZERO)) {
                continue;
            }

            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableLedgerQty);
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);

            var cost = createMaterialCost(ledger, deductConsumeQty, deductLedgerQty, conversionRate);
            result.add(cost);

            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) {
                break;
            }
        }

        return result;
    }

    private List<BulkMaterialCost> finalShipmentOut(
            BulkShipment bulkShipment,
            Long productionScheduleId,
            Long materialId) {

        var ledgers = ledgerRepository
            .findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(
                productionScheduleId,
                materialId,
                BigDecimal.ZERO
            );

        if (ledgers.isEmpty()) {
            return List.of();
        }

        var material = ledgers.get(0).getMaterial();
        var conversionRate = material != null && material.getConversionRate() != null
            ? material.getConversionRate()
            : BigDecimal.ONE;

        List<BulkMaterialCost> result = new ArrayList<>();

        for (var ledger : ledgers) {
            var ledgerQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) {
                continue;
            }

            var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);

            var cost = createMaterialCost(ledger, consumeQty, ledgerQty, conversionRate);
            result.add(cost);
        }

        return result;
    }

    private BulkMaterialCost createMaterialCost(
            MaterialLedger ledger,
            BigDecimal consumeQty,
            BigDecimal ledgerQty,
            BigDecimal conversionRate) {

        var receiptItem = ledger.getReceiptItem();
        var material = receiptItem.getMaterial();

        var cost = new BulkMaterialCost();

        cost.setReceiptItem(receiptItem);

        cost.setReceipt(receiptItem.getReceipt());
        cost.setSettlement(receiptItem.getSettlement());
        cost.setProductionSchedule(receiptItem.getProductionSchedule());
        cost.setMaterial(receiptItem.getMaterial());
        cost.setSupplier(receiptItem.getSupplier());
        cost.setFactory(receiptItem.getReceiveFactory());
        cost.setCustomer(receiptItem.getCustomer());
        cost.setStyle(receiptItem.getStyle());
        cost.setBulkOrder(receiptItem.getBulkOrder());
        cost.setContract(receiptItem.getReceipt() != null ? receiptItem.getReceipt().getContract() : null);
        cost.setCompany(cost.getContract() != null ? cost.getContract().getCompany() : null);
        cost.setCurrency(cost.getContract() != null ? cost.getContract().getCurrency() : null);

        cost.setConversionRate(conversionRate);
        cost.setPurchaseUnit(material != null ? material.getPurchaseUnit() : null);
        cost.setBaseUnit(material != null ? material.getBaseUnit() : null);

        cost.setConsumeQty(consumeQty);
        cost.setLedgerQty(ledgerQty);
        cost.setInvoiceUnitPrice(receiptItem.getInvoiceUnitPrice());
        cost.calculateAmount();

        return cost;
    }

    public void effectShipmentCost(
            List<BulkMaterialCost> materialCosts,
            LocalDate shipDate) {

        for (var cost : materialCosts) {
            var existing = transactionRepository.findByBulkMaterialCostId(cost.getId());
            AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

            cost.setShipDate(shipDate);

            var ledger = ledgerRepository
                .findByReceiptItemId(cost.getReceiptItem().getId())
                .orElse(null);

            if (ledger == null) {
                continue;
            }

            var transaction = MaterialLedgerTransaction.out(
                MaterialLedgerBizType.SHIPMENT,
                cost.getLedgerQty(),
                cost.getConsumeAmount(),
                shipDate
            );
            transaction.setLedger(ledger);
            transaction.setBulkMaterialCostId(cost.getId());
            transactionRepository.save(transaction);

            ledger.ledgerOut(
                MaterialLedgerBizType.SHIPMENT,
                cost.getLedgerQty(),
                cost.getConsumeAmount(),
                shipDate,
                cost.getId()
            );
            ledgerRepository.save(ledger);
        }
    }

    public void revokeShipmentCost(List<BulkMaterialCost> materialCosts) {
        for (var cost : materialCosts) {
            var transactions = transactionRepository
                .findByBulkMaterialCostId(cost.getId());

            for (var transaction : transactions) {
                var ledger = transaction.getLedger();

                transactionRepository.delete(transaction);

                ledger.getTransactions().removeIf(t ->
                    t.getId().equals(transaction.getId()));
                ledger.recalculateBalance();
                ledgerRepository.save(ledger);
            }
        }
    }
}