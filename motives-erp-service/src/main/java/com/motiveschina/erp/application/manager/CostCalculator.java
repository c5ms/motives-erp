package com.motiveschina.erp.application.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.financial.material.*;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * 成本计算器
 * <p>
 * 负责：成本计算（FIFO）、成本生效/撤销
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：消耗数量 = 台账数量 × 换算率</li>
 *   <li>公式：成本金额 = 台账数量 × 开票单价</li>
 *   <li>规则：FIFO按结算日期排序，先入先出扣减台账余额</li>
 *   <li>规则：末次出货清空所有台账余额，不计消耗数量</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>添加出货单 → calculateMaterialCosts → BulkShipmentCostService.addShipments()</li>
 *   <li>成本生效 → applyShipmentCost → BulkShipmentCostService.submit()</li>
 *   <li>成本撤销 → revokeShipmentCost → BulkShipmentCostService.revoke()</li>
 * </ul>
 *
 * <h3>关联组件</h3>
 * <ul>
 *   <li>CostManager：成本账生成（各主体费用明细汇总）</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class CostCalculator {

    private final MaterialInboundLedgerRepository ledgerRepository;
    private final MaterialInboundLedgerTransactionRepository transactionRepository;
    private final MaterialIntercompanyLedgerRepository intercompanyLedgerRepository;
    private final MaterialIntercompanyLedgerTransactionRepository intercompanyTransactionRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialCalculator materialCalculator;
    private final MaterialRepository materialRepository;

    /**
     * 计算出货物料成本
     * <p>
     * 场景：添加出货单到成本单时，计算物料消耗成本
     * <br>
     * 流程：解析BOM物料 → 区分末次/普通出货 → FIFO计算成本明细
     * </p>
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

        // 规则：末次出货清空该排产所有台账余额，生成成本明细
        if (isFinal) {
            return calculateFinalShipmentCosts(scheduleId, materialCalculator.resolveMaterialIds(bulkMaterials, items));
        }

        var materialConsumption = materialCalculator.calculateMaterialConsumption(bulkMaterials, items);
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var entry : materialConsumption.entrySet()) {
            result.addAll(calculateFifoCosts(scheduleId, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    /**
     * 生效出货成本
     * <p>
     * 场景：成本单提交生效
     * <br>
     * 规则：每条成本明细只能生效一次
     * <br>
     * 流程：扣减成本台账 → 扣减内部交易台账
     * <br>
     * 公式：出账金额 = 台账数量 × 入账单价
     * </p>
     */
    public void applyShipmentCost(List<BulkMaterialCost> materialCosts, LocalDate shipDate) {
        for (var cost : materialCosts) {
            var existing = transactionRepository.findByBulkMaterialCostId(cost.getId());
            AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

            cost.setShipDate(shipDate);

            // 步骤1：扣减成本台账
            var ledger = ledgerRepository.findByReceiptItemId(cost.getReceiptItem().getId())
                .orElseThrow(() -> new IllegalStateException("台账不存在，无法生效成本: 收料明细ID=" + cost.getReceiptItem().getId()));

            var transaction = MaterialInboundLedgerTransaction.out(MaterialInboundBizType.BULK_SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate);
            transaction.setLedger(ledger);
            transaction.setBulkMaterialCostId(cost.getId());
            transactionRepository.save(transaction);

            ledger.ledgerOut(MaterialInboundBizType.BULK_SHIPMENT, cost.getLedgerQty(), shipDate, cost.getId(), null);
            ledgerRepository.save(ledger);

            // 步骤2：扣减内部交易台账
            var intercompanyLedgerOpt = intercompanyLedgerRepository.findByReceiptItemId(cost.getReceiptItem().getId());
            if (intercompanyLedgerOpt.isPresent()) {
                var intercompanyLedger = intercompanyLedgerOpt.get();
                intercompanyLedger.ledgerOutForBulkShipment(cost.getLedgerQty(), shipDate, cost.getId());
                intercompanyLedgerRepository.save(intercompanyLedger);
            }
        }
    }

    /**
     * 撤销出货成本
     * <p>
     * 场景：成本单撤销时，回退台账出库记录
     * <br>
     * 流程：回退成本台账 → 回退内部交易台账
     * </p>
     */
    public void revokeShipmentCost(List<BulkMaterialCost> materialCosts) {
        for (var cost : materialCosts) {
            // 步骤1：回退成本台账
            var transactions = transactionRepository.findByBulkMaterialCostId(cost.getId());
            for (var transaction : transactions) {
                var ledger = transaction.getLedger();
                transactionRepository.delete(transaction);

                ledger.getTransactions().removeIf(t -> t.getId().equals(transaction.getId()));
                ledger.recalculateBalance();
                ledgerRepository.save(ledger);
            }

            // 步骤2：回退内部交易台账
            var intercompanyTxs = intercompanyTransactionRepository.findByBulkMaterialCostId(cost.getId());
            for (var tx : intercompanyTxs) {
                var intercompanyLedger = tx.getLedger();
                intercompanyTransactionRepository.delete(tx);

                intercompanyLedger.getTransactions().removeIf(t -> t.getId().equals(tx.getId()));
                intercompanyLedger.recalculateBalance();
                intercompanyLedgerRepository.save(intercompanyLedger);
            }
        }
    }

    /**
     * FIFO成本计算
     * <p>
     * 场景：普通出货时，按FIFO算法计算成本明细
     * <br>
     * 流程：查找成本台账 → 查找内部交易台账 → 按结算日期排序 → 先入先出扣减 → 生成成本明细
     * </p>
     */
    private List<BulkMaterialCost> calculateFifoCosts(Long scheduleId, Long materialId, BigDecimal requiredConsumeQty) {
        var conversionRate = getConversionRateByMaterialId(materialId);
        var remainingLedgerQty = NumberUtil.div(requiredConsumeQty, conversionRate);

        List<BulkMaterialCost> result = new ArrayList<>();

        // 步骤1：查询 MaterialInboundLedger（成本台账）
        var inboundLedgers = findInboundLedgersSortedBySettlementDate(scheduleId, materialId);
        for (var ledger : inboundLedgers) {
            var availableQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableQty, BigDecimal.ZERO)) continue;

            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableQty);
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);
            result.add(buildMaterialCost(ledger, deductConsumeQty, deductLedgerQty, conversionRate));

            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) return result;
        }

        // 步骤2：查询 MaterialIntercompanyLedger（内部交易台账）
        var intercompanyLedgers = findIntercompanyLedgersSortedBySettlementDate(scheduleId, materialId);
        for (var ledger : intercompanyLedgers) {
            var availableQty = ledger.getBalanceQty();
            if (NumberUtil.isLessOrEqual(availableQty, BigDecimal.ZERO)) continue;

            var deductLedgerQty = NumberUtil.min(remainingLedgerQty, availableQty);
            var deductConsumeQty = NumberUtil.mul(deductLedgerQty, conversionRate);
            result.add(buildMaterialCostFromIntercompany(ledger, deductConsumeQty, deductLedgerQty, conversionRate));

            remainingLedgerQty = NumberUtil.sub(remainingLedgerQty, deductLedgerQty);
            if (NumberUtil.isLessOrEqual(remainingLedgerQty, BigDecimal.ZERO)) return result;
        }

        return result;
    }

    /**
     * 末次出货成本计算
     * <p>
     * 场景：末次出货时，清空该排产所有台账余额
     * <br>
     * 流程：查找成本台账 → 查找内部交易台账 → 清空余额 → 生成成本明细
     * </p>
     */
    private List<BulkMaterialCost> calculateFinalShipmentCosts(Long scheduleId, Set<Long> materialIds) {
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var materialId : materialIds) {
            var conversionRate = getConversionRateByMaterialId(materialId);

            // 步骤1：查询 MaterialInboundLedger（成本台账）
            for (var ledger : findInboundLedgers(scheduleId, materialId)) {
                var ledgerQty = ledger.getBalanceQty();
                if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) continue;

                var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);
                result.add(buildMaterialCost(ledger, consumeQty, ledgerQty, conversionRate));
            }

            // 步骤2：查询 MaterialIntercompanyLedger（内部交易台账）
            for (var ledger : findIntercompanyLedgers(scheduleId, materialId)) {
                var ledgerQty = ledger.getBalanceQty();
                if (NumberUtil.isLessOrEqual(ledgerQty, BigDecimal.ZERO)) continue;

                var consumeQty = NumberUtil.mul(ledgerQty, conversionRate);
                result.add(buildMaterialCostFromIntercompany(ledger, consumeQty, ledgerQty, conversionRate));
            }
        }
        return result;
    }

    /**
     * 构建物料成本明细
     * <p>
     * 场景：FIFO/末次出货时，构建成本明细对象
     * <br>
     * 流程：从台账继承业务属性 → 设置数量和金额 → 计算成本
     * </p>
     */
    private BulkMaterialCost buildMaterialCost(MaterialInboundLedger ledger, BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
        var receiptItem = ledger.getReceiptItem();
        var material = receiptItem.getMaterial();
        if (material == null) {
            material = ledger.getMaterial();
        }
        if (material == null && receiptItem.getContractEntry() != null) {
            material = receiptItem.getContractEntry().getMaterial();
        }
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
        // 规则：从台账继承收料明细的所有业务属性
        cost.calculateAmount();

        return cost;
    }

    private List<MaterialInboundLedger> findInboundLedgers(Long scheduleId, Long materialId) {
        return ledgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialInboundLedger> findInboundLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findInboundLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(ledger -> ledger.getSettlement().getSettlementDate(), Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private List<MaterialIntercompanyLedger> findIntercompanyLedgers(Long scheduleId, Long materialId) {
        return intercompanyLedgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialIntercompanyLedger> findIntercompanyLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findIntercompanyLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(
                ledger -> ledger.getReceiptItem().getSettlement().getSettlementDate(),
                Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private BigDecimal getConversionRateByMaterialId(Long materialId) {
        var material = materialRepository.findById(materialId).orElse(null);
        return material != null && material.getConversionRate() != null ? material.getConversionRate() : BigDecimal.ONE;
    }

    /**
     * 从内部交易台账构建物料成本明细
     * <p>
     * 场景：物料已出口报关，台账在买方（MaterialIntercompanyLedger）
     * <br>
     * 规则：成本单价 = receiptItem.invoiceUnitPrice（不含加价）
     * </p>
     */
    private BulkMaterialCost buildMaterialCostFromIntercompany(MaterialIntercompanyLedger ledger,
                                                                BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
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
}
