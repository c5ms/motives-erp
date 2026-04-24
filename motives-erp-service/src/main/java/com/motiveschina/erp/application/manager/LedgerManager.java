package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.customer.CustomerMarkupCoefficientRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedgerTransactionRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipment;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * 台账管理器
 * <p>
 * 职责：采购结算台账、物料出口出运台账的创建与撤销，以及台账同步逻辑
 * </p>
 *
 * <h3>核心概念</h3>
 * <ul>
 *   <li>采购结算台账：采购结算生效时创建，记录入库（SETTLEMENT, IN）</li>
 *   <li>出运台账：物料出口出运提交时创建，记录入库（SHIPMENT, IN）</li>
 *   <li>同步逻辑：同一合同下同一物料的采购结算台账和出运台账需要双向同步</li>
 * </ul>
 *
 * <h3>同步规则</h3>
 * <ul>
 *   <li>采购结算时：如有出运台账，采购结算台账添加出账记录（数量=出运台账入账数量）</li>
 *   <li>出运时：如有采购结算台账，采购结算台账添加出账记录（数量=出运数量）</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class LedgerManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final MaterialLedgerTransactionRepository transactionRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;
    private final CustomerMarkupCoefficientRepository customerMarkupCoefficientRepository;

    // ==================== 采购结算台账 ====================

    /**
     * 创建结算台账并同步出运台账
     * <p>
     * 场景：采购结算生效后，为每条收料明细创建台账
     * <br>
     * 流程：遍历收料明细 → 过滤有效结算数量 → 创建台账 → 入库登记 → 同步出运台账
     * </p>
     */
    public void createLedgersForSettlement(MaterialPurchaseSettlement settlement, List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(receipts), "收料单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                // 规则：结算数量 > 0 才创建台账
                if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(item.getSettledQty()), BigDecimal.ZERO)) {
                    continue;
                }

                var ledger = new MaterialLedger();
                ledger.syncFromReceiptItem(item);
                // 公式：inAmount = settledQty × invoiceUnitPrice
                var inAmount = NumberUtil.mul(item.getSettledQty(), item.getInvoiceUnitPrice());
                ledger.ledgerIn(MaterialLedgerBizType.SETTLEMENT, item.getSettledQty(), inAmount, settlement.getSettlementDate(), item);
                ledgerRepository.save(ledger);

                syncShipmentLedgerToSettlementLedger(ledger, settlement.getSettlementDate());
            }
        }
    }

    /**
     * 撤销结算台账
     * <p>
     * 场景：采购结算撤销后，删除台账
     * <br>
     * 流程：遍历收料明细 → 查找台账 → 校验无出库记录 → 删除台账
     * </p>
     */
    public void deleteLedgersForSettlement(MaterialPurchaseSettlement settlement, List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                ledgerRepository.findByReceiptItemId(item.getId()).ifPresent(ledger -> {
                    // 规则：台账无出库记录才可撤销（已消耗物料不可撤销）
                    AssertionUtils.must(NumberUtil.isLessOrEqual(NumberUtil.nullToZero(ledger.getOutQty()), BigDecimal.ZERO),
                        "台账已有出库记录，无法撤销");
                    ledgerRepository.delete(ledger);
                });
            }
        }
    }

    // ==================== 物料出口出运台账 ====================

    /**
     * 创建物料出口出运台账并同步采购结算台账
     * <p>
     * 场景：出运订舱提交（DRAFT → PENDING），货物类型为 MATERIAL，报关类型为 EXPORT
     * <br>
     * 流程：获取出运委托 → 获取物料出运明细 → 创建台账 → 入库登记 → 同步采购结算台账
     * </p>
     */
    public void createLedgersForExport(DeliveryBooking booking) {
        AssertionUtils.must(booking != null, "出运订舱不能为空");
        // 规则：货物类型必须为物料
        AssertionUtils.must(booking.getGoodType() == DeliveryGoodType.MATERIAL, "货物类型必须为物料");
        // 规则：报关类型必须为出口
        AssertionUtils.must(booking.getTradeMode() == DeliveryTradeMode.EXPORT, "报关类型必须为出口");

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        if (CollUtil.isEmpty(requests)) {
            return;
        }

        var buyer = booking.getBuyer();
        var isOverseas = buyer != null && Boolean.TRUE.equals(buyer.getIsOverseas());
        var businessDate = LocalDate.now();

        for (var request : requests) {
            var shipments = materialPurchaseShipmentRepository.findByDeliveryRequestId(request.getId());
            for (var shipment : shipments) {
                var ledger = new MaterialLedger();
                ledger.setDeliveryBookingId(booking.getId());
                ledger.setDeliveryRequestId(request.getId());
                ledger.setMaterialShipmentId(shipment.getId());
                ledger.setBuyer(buyer);
                ledger.setIsOverseas(isOverseas);
                ledger.setMaterial(shipment.getMaterial());
                ledger.setSupplier(shipment.getSupplier());
                ledger.setCustomer(shipment.getCustomer());
                ledger.setStyle(shipment.getStyle());
                ledger.setContract(shipment.getContract());

                var currency = booking.getCurrency();
                if (currency == null && shipment.getContract() != null) {
                    currency = shipment.getContract().getCurrency();
                }
                ledger.setCurrency(currency);

                var receiptItem = shipment.getReceiptItem();
                if (receiptItem != null) {
                    ledger.setFactory(receiptItem.getReceiveFactory());
                    ledger.setBulkOrder(receiptItem.getBulkOrder());
//                    ledger.setInvoiceUnitPrice(receiptItem.getInvoiceUnitPrice());
                }

                if (isOverseas && shipment.getAdjustedUnitPrice() != null) {
                    ledger.setSettledUnitPrice(shipment.getAdjustedUnitPrice());
                } else if (receiptItem != null) {
                    ledger.setSettledUnitPrice(receiptItem.getSettledUnitPrice());
                }

                var qty = NumberUtil.nullToZero(shipment.getShipQuantity());
                var amount = isOverseas && shipment.getAdjustedAmount() != null
                    ? NumberUtil.nullToZero(shipment.getAdjustedAmount())
                    : NumberUtil.nullToZero(shipment.getTotalAmount());

                ledger.ledgerShipment(MaterialLedgerBizType.MATERIAL_SHIPMENT, qty, amount, businessDate,
                    booking.getId(), request.getId(), shipment.getId());
                ledgerRepository.save(ledger);

                syncShipmentLedgerToSettlementLedger(shipment, businessDate);
            }
        }
    }

    /**
     * 删除物料出口出运台账
     * <p>
     * 场景：出运订舱撤回（从 EFFECTIVE 状态撤回到 DRAFT）
     * <br>
     * 流程：获取出运台账 → 删除采购结算台账上的出账记录 → 删除出运台账
     * </p>
     */
    public void deleteLedgersForExport(DeliveryBooking booking) {
        AssertionUtils.must(booking != null, "出运订舱不能为空");

        var shipmentLedgers = ledgerRepository.findByDeliveryBookingId(booking.getId());
        if (CollUtil.isEmpty(shipmentLedgers)) {
            return;
        }

        var materialShipmentIds = shipmentLedgers.stream()
            .map(MaterialLedger::getMaterialShipmentId)
            .filter(Objects::nonNull)
            .toList();

        for (var materialShipmentId : materialShipmentIds) {
            var outTransactions = transactionRepository.findByMaterialShipmentId(materialShipmentId);
            for (var tx : outTransactions) {
                var ledger = tx.getLedger();
                if (ledger != null && ledger.getReceiptItem() != null) {
                    ledger.removeTransactionsByMaterialShipmentId(materialShipmentId);
                    ledgerRepository.save(ledger);
                }
            }
        }

        ledgerRepository.deleteAll(shipmentLedgers);
    }

    // ==================== 私有方法（同步逻辑） ====================

    /**
     * 采购结算台账同步出运台账的出账记录
     * <p>
     * 场景：采购结算生效后，查找同一合同下同一物料的出运台账
     * <br>
     * 流程：查找出运台账 → 计算出账数量和金额 → 添加出账记录
     * </p>
     */
    private void syncShipmentLedgerToSettlementLedger(MaterialLedger settlementLedger, LocalDate businessDate) {
        var contract = settlementLedger.getContract();
        var material = settlementLedger.getMaterial();
        if (contract == null || material == null) {
            return;
        }

        var shipmentLedgers = ledgerRepository.findByContractIdAndMaterialIdAndDeliveryBookingIdNotNull(
            contract.getId(), material.getId());

        for (var shipmentLedger : shipmentLedgers) {
            var shipmentInQty = shipmentLedger.getInQty();
            // 规则：出运台账入账数量 > 0 才同步
            if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(shipmentInQty), BigDecimal.ZERO)) {
                continue;
            }

            var unitPrice = settlementLedger.getInvoiceUnitPrice();
            // 公式：outAmount = shipmentInQty × invoiceUnitPrice（保持与入账金额一致，避免负数余额）
            var outAmount = NumberUtil.mul(shipmentInQty, NumberUtil.nullToZero(unitPrice));

            settlementLedger.ledgerOutForShipmentSync(MaterialLedgerBizType.MATERIAL_SHIPMENT, shipmentInQty, outAmount,
                businessDate, shipmentLedger.getMaterialShipmentId());
            ledgerRepository.save(settlementLedger);
        }
    }

    /**
     * 出运台账同步采购结算台账的出账记录
     * <p>
     * 场景：出运提交后，查找同一合同下同一物料的采购结算台账
     * <br>
     * 流程：查找采购结算台账 → 计算出账数量和金额 → 添加出账记录
     * </p>
     */
    private void syncShipmentLedgerToSettlementLedger(MaterialPurchaseShipment shipment, LocalDate businessDate) {
        var contract = shipment.getContract();
        var material = shipment.getMaterial();
        if (contract == null || material == null) {
            return;
        }

        var settlementLedgers = ledgerRepository.findByContractIdAndMaterialIdAndReceiptItemIdNotNull(
            contract.getId(), material.getId());

        var shipmentQty = NumberUtil.nullToZero(shipment.getShipQuantity());
        // 规则：出运数量 > 0 才同步
        if (NumberUtil.isLessOrEqual(shipmentQty, BigDecimal.ZERO)) {
            return;
        }

        for (var settlementLedger : settlementLedgers) {
            var unitPrice = settlementLedger.getInvoiceUnitPrice();
            // 公式：outAmount = shipmentQty × invoiceUnitPrice（保持与入账金额一致，避免负数余额）
            var outAmount = NumberUtil.mul(shipmentQty, NumberUtil.nullToZero(unitPrice));
            settlementLedger.ledgerOutForShipmentSync(MaterialLedgerBizType.MATERIAL_SHIPMENT, shipmentQty, outAmount,
                businessDate, shipment.getId());
            ledgerRepository.save(settlementLedger);
        }
    }
}
