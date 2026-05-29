package com.motiveschina.erp.application.manager.support;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.Money;
import com.motiveschina.erp.domain.financial.material.*;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
import com.motiveschina.erp.framework.utils.AmountUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * 大货成本计算器
 * <p>
 * 定位：CostManager 的辅助类，负责 FIFO 成本计算
 * </p>
 *
 * <h3>职责边界</h3>
 * <ul>
 *   <li>只负责计算：FIFO算法、成本明细生成</li>
 *   <li>不负责校验：信任上游 CostManager 已校验</li>
 *   <li>不负责状态变更：只生成对象，不保存/删除</li>
 * </ul>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>公式：消耗数量 = 台账数量 × 换算率</li>
 *   <li>公式：成本金额(原币) = 台账数量 × 开票单价 ÷ (1 + taxRate/100)（去税，与台账口径一致）</li>
 *   <li>规则：非人民币不去税，成本金额 = 台账数量 × 开票单价</li>
 *   <li>规则：FIFO按结算日期排序，先入先出扣减台账余额</li>
 *   <li>规则：末次出货清空所有台账余额，不计消耗数量</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>普通出货 → calculateFifoCosts → CostManager.calculateMaterialCosts()</li>
 *   <li>末次出货 → calculateFinalShipmentCosts → CostManager.calculateMaterialCosts()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class BulkCostCalculator {

    private final MaterialInboundLedgerRepository ledgerRepository;
    private final MaterialIntercompanyLedgerRepository intercompanyLedgerRepository;
    private final MaterialRepository materialRepository;

    /**
     * FIFO成本计算
     * <p>
     * 场景：普通出货时，按FIFO算法计算成本明细
     * <br>
     * 流程：查找成本台账 → 查找内部交易台账 → 按结算日期排序 → 先入先出扣减 → 生成成本明细
     * </p>
     */
    public List<BulkMaterialCost> calculateFifoCosts(Long scheduleId, Long materialId, BigDecimal requiredConsumeQty) {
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
    public List<BulkMaterialCost> calculateFinalShipmentCosts(Long scheduleId, Set<Long> materialIds) {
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
        var materialBatch = ledger.getMaterialBatch();
        var material = materialBatch.getMaterial();
        if (material == null) {
            material = ledger.getMaterial();
        }
        if (material == null && materialBatch.getPurchaseOrderEntry() != null) {
            material = materialBatch.getPurchaseOrderEntry().getMaterial();
        }
        var receipt = materialBatch.getMaterialReceipt();
        var contract = receipt != null ? receipt.getPurchaseOrder() : null;

        var cost = new BulkMaterialCost();
        cost.setMaterialBatch(materialBatch);
        cost.setMaterialReceipt(receipt);
        cost.setPurchaseSettlement(materialBatch.getPurchaseSettlement());
        cost.setProductionSchedule(materialBatch.getProductionSchedule());
        cost.setMaterial(material);
        cost.setSupplier(materialBatch.getSupplier());
        cost.setFactory(materialBatch.getReceiveFactory());
        cost.setCustomer(materialBatch.getCustomer());
        cost.setStyle(materialBatch.getStyle());
        cost.setBulkOrder(materialBatch.getBulkOrder());
        cost.setPurchaseOrder(contract);
        cost.setCompany(contract != null ? contract.getCompany() : null);
        cost.setCurrency(contract != null ? contract.getCurrency() : null);
        cost.setTaxRate(contract != null ? contract.getTaxRate() : null);

        cost.setMaterialColor(material != null ? material.getColor() : null);
        cost.setMaterialColorEn(material != null ? material.getColorEn() : null);
        cost.setMaterialCategory(material != null ? material.getCategory() : null);
        cost.setPurchaseOrderNo(contract != null ? contract.getNo() : null);

        cost.setConversionRate(conversionRate);
        cost.setPurchaseUnit(material != null ? material.getPurchaseUnit() : null);
        cost.setBaseUnit(material != null ? material.getBaseUnit() : null);
        cost.setConsumeQty(consumeQty);
        cost.setLedgerQty(ledgerQty);
        var invoiceUnitPrice = materialBatch.getInvoiceUnitPrice();
        cost.setInvoiceUnitPrice(invoiceUnitPrice);

        // 公式：成本金额(原币) = 台账数量 × 开票单价 ÷ (1 + taxRate/100)（去税）
        // 规则：非人民币不去税
        // 规则：金额先舍入到2位
        var consumeAmount = AmountUtil.roundMoney(ledgerQty)
            .multiply(invoiceUnitPrice != null ? invoiceUnitPrice : BigDecimal.ZERO)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        var taxRateValue = contract != null ? contract.getTaxRate() : null;
        if (taxRateValue != null && taxRateValue.compareTo(BigDecimal.ZERO) > 0 && Money.isRmb(cost.getCurrency())) {
            var taxRateDecimal = taxRateValue.divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            consumeAmount = AmountUtil.roundMoney(consumeAmount.divide(BigDecimal.ONE.add(taxRateDecimal), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        }
        cost.setConsumeAmount(consumeAmount);

        return cost;
    }

    private List<MaterialInboundLedger> findInboundLedgers(Long scheduleId, Long materialId) {
        return ledgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialInboundLedger> findInboundLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findInboundLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(ledger -> ledger.getPurchaseSettlement().getSettlementDate(), Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private List<MaterialIntercompanyLedger> findIntercompanyLedgers(Long scheduleId, Long materialId) {
        return intercompanyLedgerRepository.findByProductionScheduleIdAndMaterialIdAndBalanceQtyGreaterThan(scheduleId, materialId, BigDecimal.ZERO);
    }

    private List<MaterialIntercompanyLedger> findIntercompanyLedgersSortedBySettlementDate(Long scheduleId, Long materialId) {
        return findIntercompanyLedgers(scheduleId, materialId).stream()
            .sorted(Comparator.comparing(
                ledger -> {
                    var batch = ledger.getMaterialBatch();
                    if (batch == null) return null;
                    var settlement = batch.getPurchaseSettlement();
                    return settlement != null ? settlement.getSettlementDate() : null;
                },
                Comparator.nullsLast(Comparator.naturalOrder())))
            .toList();
    }

    private BigDecimal getConversionRateByMaterialId(Long materialId) {
        var material = materialRepository.findById(materialId).orElse(null);
        if (material == null || material.getConversionRate() == null || material.getConversionRate().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }
        return material.getConversionRate();
    }

    /**
     * 从内部交易台账构建物料成本明细
     * <p>
     * 场景：物料已出口报关，台账在买方（MaterialIntercompanyLedger）
     * <br>
     * 规则：成本单价 = materialBatch.invoiceUnitPrice（不含加价）
     * </p>
     */
    private BulkMaterialCost buildMaterialCostFromIntercompany(MaterialIntercompanyLedger ledger,
                                                               BigDecimal consumeQty, BigDecimal ledgerQty, BigDecimal conversionRate) {
        var materialBatch = ledger.getMaterialBatch();
        var material = materialBatch.getMaterial();
        var receipt = materialBatch.getMaterialReceipt();
        var contract = receipt != null ? receipt.getPurchaseOrder() : null;

        var cost = new BulkMaterialCost();
        cost.setMaterialBatch(materialBatch);
        cost.setMaterialReceipt(receipt);
        cost.setPurchaseSettlement(materialBatch.getPurchaseSettlement());
        cost.setProductionSchedule(materialBatch.getProductionSchedule());
        cost.setMaterial(material);
        cost.setSupplier(materialBatch.getSupplier());
        cost.setFactory(materialBatch.getReceiveFactory());
        cost.setCustomer(materialBatch.getCustomer());
        cost.setStyle(materialBatch.getStyle());
        cost.setBulkOrder(materialBatch.getBulkOrder());
        cost.setPurchaseOrder(contract);
        cost.setCompany(contract != null ? contract.getCompany() : null);
        cost.setCurrency(contract != null ? contract.getCurrency() : null);
        cost.setTaxRate(contract != null ? contract.getTaxRate() : null);

        cost.setMaterialColor(material != null ? material.getColor() : null);
        cost.setMaterialColorEn(material != null ? material.getColorEn() : null);
        cost.setMaterialCategory(material != null ? material.getCategory() : null);
        cost.setPurchaseOrderNo(contract != null ? contract.getNo() : null);

        cost.setConversionRate(conversionRate);
        cost.setPurchaseUnit(material != null ? material.getPurchaseUnit() : null);
        cost.setBaseUnit(material != null ? material.getBaseUnit() : null);
        cost.setConsumeQty(consumeQty);
        cost.setLedgerQty(ledgerQty);
        var invoiceUnitPrice = materialBatch.getInvoiceUnitPrice();
        cost.setInvoiceUnitPrice(invoiceUnitPrice);

        // 公式：成本金额(原币) = 台账数量 × 开票单价 ÷ (1 + taxRate/100)（去税）
        // 规则：非人民币不去税
        // 规则：金额先舍入到2位
        var consumeAmount = AmountUtil.roundMoney(ledgerQty)
            .multiply(invoiceUnitPrice != null ? invoiceUnitPrice : BigDecimal.ZERO)
            .setScale(DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
        var taxRateValue = contract != null ? contract.getTaxRate() : null;
        if (taxRateValue != null && taxRateValue.compareTo(BigDecimal.ZERO) > 0 && Money.isRmb(cost.getCurrency())) {
            var taxRateDecimal = taxRateValue.divide(BigDecimal.valueOf(100), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP);
            consumeAmount = AmountUtil.roundMoney(consumeAmount.divide(BigDecimal.ONE.add(taxRateDecimal), DomainConstants.CALCULATION_SCALE, RoundingMode.HALF_UP));
        }
        cost.setConsumeAmount(consumeAmount);

        return cost;
    }
}
