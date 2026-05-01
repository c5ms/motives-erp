package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import com.motiveschina.erp.application.manager.support.BulkCostCalculator;
import com.motiveschina.erp.application.manager.support.FinancialCostCalculator;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialRepository;
import com.motiveschina.erp.domain.bulk.cost.BulkMaterialCost;
import com.motiveschina.erp.domain.bulk.cost.BulkShipmentCost;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipment;
import com.motiveschina.erp.domain.bulk.shipment.BulkShipmentRepository;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.financial.cost.ShipmentCostLedgerRepository;
import com.motiveschina.erp.domain.financial.material.*;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.sys.exchange.ExchangeRateList;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 成本管理器
 * <p>
 * 负责走货成本的全生命周期管理，包括台账操作、成本账生成
 * </p>
 *
 * <h3>职责</h3>
 * <ul>
 *   <li>成本计算：通过 BulkCostCalculator 执行 FIFO 成本计算</li>
 *   <li>台账操作：执行台账出账/回退（状态变更逻辑）</li>
 *   <li>成本账生成：生成各主体费用明细用于利润分析</li>
 *   <li>状态管理：标记/还原出货单的成本账状态</li>
 * </ul>
 *
 * <h3>入口函数</h3>
 * <ul>
 *   <li>calculateMaterialCosts(shipment)：计算出货物料成本</li>
 *   <li>generateCostLedgers(cost)：成本单生效，台账扣减 + 成本账生成 + 状态标记</li>
 *   <li>revokeCostLedgers(cost)：成本单撤销，台账回退 + 成本账删除 + 状态还原</li>
 * </ul>
 *
 * <h3>辅助类</h3>
 * <ul>
 *   <li>BulkCostCalculator：FIFO 成本计算（算法封装）</li>
 * </ul>
 *
 * <h3>触发场景</h3>
 * <ul>
 *   <li>添加出货单 → calculateMaterialCosts → BulkShipmentCostService.addShipments()</li>
 *   <li>成本生效 → generateCostLedgers → BulkShipmentCostService.submit()</li>
 *   <li>成本撤销 → revokeCostLedgers → BulkShipmentCostService.revoke()</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class CostManager {

    private final ShipmentCostLedgerRepository costLedgerRepository;
    private final BulkShipmentRepository shipmentRepository;
    private final OtherFeeRepository otherFeeRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialIntercompanyLedgerTransactionRepository intercompanyTransactionRepository;
    private final MaterialInboundLedgerRepository inboundLedgerRepository;
    private final MaterialInboundLedgerTransactionRepository inboundTransactionRepository;
    private final MaterialIntercompanyLedgerRepository intercompanyLedgerRepository;
    private final BulkMaterialRepository bulkMaterialRepository;
    private final MaterialCalculator materialCalculator;
    private final BulkCostCalculator bulkCostCalculator;

    /**
     * 计算出货物料成本
     * <p>
     * 场景：添加出货单到成本单时，计算物料消耗成本
     * <br>
     * 流程：校验参数 → 解析BOM物料 → 区分末次/普通出货 → FIFO计算成本明细
     * </p>
     */
    public List<BulkMaterialCost> calculateMaterialCosts(BulkShipment shipment) {
        AssertionUtils.notNull(shipment, "出货单不能为空");
        AssertionUtils.notNull(shipment.getProductionSchedule(), "出货单未关联排产");
        AssertionUtils.must(CollUtil.isNotEmpty(shipment.getItems()), "出货明细不能为空");

        var schedule = shipment.getProductionSchedule();
        var bomId = schedule.getBulkOrder().getBom().getId();
        var bulkMaterials = bulkMaterialRepository.findByBomIdAndConfirmed(bomId);
        var scheduleId = schedule.getId();
        var isFinal = Boolean.TRUE.equals(shipment.getIsFinal());

        if (isFinal) {
            return bulkCostCalculator.calculateFinalShipmentCosts(scheduleId, materialCalculator.resolveMaterialIds(bulkMaterials, shipment.getItems()));
        }

        var materialConsumption = materialCalculator.calculateMaterialConsumption(bulkMaterials, shipment.getItems());
        List<BulkMaterialCost> result = new ArrayList<>();
        for (var entry : materialConsumption.entrySet()) {
            result.addAll(bulkCostCalculator.calculateFifoCosts(scheduleId, entry.getKey(), entry.getValue()));
        }
        return result;
    }

    /**
     * 生成成本账
     * <p>
     * 场景：成本单提交生效
     * <br>
     * 流程：台账扣减 → 删除旧明细 → 按出货单生成各主体费用明细 → 标记状态
     * </p>
     */
    public void generateCostLedgers(BulkShipmentCost cost) {
        AssertionUtils.notNull(cost, "成本单不能为空");

        for (var mc : cost.getMaterialCosts()) {
            AssertionUtils.notNull(mc.getBulkShipment(), "物料出货单不能为空");
            AssertionUtils.notNull(mc.getBulkShipment().getShipDate(), "出货日期不能为空");
            applyShipmentCost(mc, mc.getBulkShipment().getShipDate());
        }

        costLedgerRepository.deleteByShipmentCostId(cost.getId());

        var exchangeRateList = ExchangeRateList.of(cost.getRateMap());
        var customsDate = cost.getCustomsDeclarationDate();

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());
        var otherFees = otherFeeRepository.findByCostId(cost.getId());

        var calculator = new FinancialCostCalculator(exchangeRateList, customsDate);
        calculator.addOtherFees(otherFees);

        for (var shipment : shipments) {
            AssertionUtils.must(shipment.canCost(), "成衣已入成本账，不能重复入账");

            var materialCosts = cost.getMaterialCosts().stream()
                .filter(mc -> AssertionUtils.hasTheSameId(mc.getBulkShipment(), shipment))
                .toList();

            var shippingDetails = cost.getShippingCostDetails().stream()
                .filter(d -> AssertionUtils.hasTheSameId(d.getBulkShipment(), shipment))
                .toList();

            var freightCosts = cost.getMaterialCosts().stream()
                .filter(mc -> AssertionUtils.hasTheSameId(mc.getBulkShipment(), shipment) && mc.getFreightCosts() != null)
                .flatMap(mc -> mc.getFreightCosts().stream())
                .toList();

            var intercompanyTransactions = intercompanyTransactionRepository.findBulkShipmentOutTransactions(
                MaterialIntercompanyBizType.BULK_SHIPMENT,
                MaterialLedgerDirection.OUT,
                materialCosts.stream().map(BulkMaterialCost::getId).filter(Objects::nonNull).toList()
            );

            var inboundLedgerTransactions = inboundTransactionRepository.findBulkShipmentOutTransactions(
                MaterialInboundBizType.BULK_SHIPMENT,
                MaterialLedgerDirection.OUT,
                materialCosts.stream().map(BulkMaterialCost::getId).filter(Objects::nonNull).toList()
            );

            calculator.addShippingDetails(shipment, shippingDetails);
            calculator.addFreightCosts(shipment, freightCosts);
            calculator.addInboundLedgerTransactions(shipment, inboundLedgerTransactions);
            calculator.addIntercompanyTransactions(shipment, intercompanyTransactions);
            calculator.addProcessingCost(shipment);
            calculator.addTaxCost(shipment);
            calculator.addCommissionCosts(shipment);

            shipment.markCostLedgered();
        }

        var ledgers = calculator.buildAllLedgers();
        costLedgerRepository.saveAll(ledgers);

        shipmentRepository.saveAll(shipments);
    }

    /**
     * 撤销成本账
     * <p>
     * 场景：成本单撤销
     * <br>
     * 流程：台账回退 → 删除成本账 → 还原状态
     * </p>
     */
    public void revokeCostLedgers(BulkShipmentCost cost) {
        AssertionUtils.notNull(cost, "成本单不能为空");

        for (var mc : cost.getMaterialCosts()) {
            revokeShipmentCost(mc);
        }

        var shipments = shipmentRepository.findByShipmentCost_Id(cost.getId());
        for (var shipment : shipments) {
            costLedgerRepository.deleteByBulkShipmentId(shipment.getId());
            shipment.clearCostLedgered();
            shipmentRepository.save(shipment);
        }
    }

    private void applyShipmentCost(BulkMaterialCost cost, LocalDate shipDate) {
        var existing = inboundTransactionRepository.findByBulkMaterialCostId(cost.getId());
        AssertionUtils.must(existing.isEmpty(), "物料成本已生效，不可重复操作: " + cost.getId());

        cost.setShipDate(shipDate);

        var ledger = inboundLedgerRepository.findByReceiptItemId(cost.getReceiptItem().getId()).orElseThrow(() -> BusinessException.of("台账不存在，无法生效成本: 收料明细ID=" + cost.getReceiptItem().getId()));

        var transaction = MaterialInboundLedgerTransaction.out(MaterialInboundBizType.BULK_SHIPMENT, cost.getLedgerQty(), cost.getConsumeAmount(), shipDate);
        transaction.setLedger(ledger);
        transaction.setBulkMaterialCostId(cost.getId());
        inboundTransactionRepository.save(transaction);

        ledger.ledgerOut(MaterialInboundBizType.BULK_SHIPMENT, cost.getLedgerQty(), shipDate, cost.getId(), null);
        inboundLedgerRepository.save(ledger);

        var intercompanyLedgerOpt = intercompanyLedgerRepository.findByReceiptItemId(cost.getReceiptItem().getId());
        if (intercompanyLedgerOpt.isPresent()) {
            var intercompanyLedger = intercompanyLedgerOpt.get();
            intercompanyLedger.ledgerOutForBulkShipment(cost.getLedgerQty(), shipDate, cost.getId());
            intercompanyLedgerRepository.save(intercompanyLedger);
        }
    }

    private void revokeShipmentCost(BulkMaterialCost cost) {
        var transactions = inboundTransactionRepository.findByBulkMaterialCostId(cost.getId());
        for (var transaction : transactions) {
            var ledger = transaction.getLedger();
            inboundTransactionRepository.delete(transaction);

            ledger.getTransactions().removeIf(t -> AssertionUtils.hasTheSameId(t, transaction));
            ledger.recalculateBalance();
            inboundLedgerRepository.save(ledger);
        }

        var intercompanyTxs = intercompanyTransactionRepository.findByBulkMaterialCostId(cost.getId());
        for (var tx : intercompanyTxs) {
            var intercompanyLedger = tx.getLedger();
            intercompanyTransactionRepository.delete(tx);

            intercompanyLedger.getTransactions().removeIf(t -> AssertionUtils.hasTheSameId(t, tx));
            intercompanyLedger.recalculateBalance();
            intercompanyLedgerRepository.save(intercompanyLedger);
        }
    }
}
