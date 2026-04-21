package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.core.DeliveryGoodType;
import com.motiveschina.erp.domain.delivery.core.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseShipmentRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 台账管理器
 * 职责：采购结算台账的创建与撤销
 */
@Component
@RequiredArgsConstructor
public class LedgerManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final MaterialPurchaseShipmentRepository materialPurchaseShipmentRepository;

    // ==================== 公开方法（台账生命周期） ====================

    /**
     * 创建结算台账
     * <p>
     * 场景：采购结算生效后，为每条收料明细创建台账 <br>
     * 流程：遍历收料明细 → 过滤有效结算数量 → 创建台账 → 入库登记 → 保存
     * </p>
     */
    public void createLedgersForSettlement(MaterialPurchaseSettlement settlement, List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(receipts), "收料单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(item.getSettledQty()), BigDecimal.ZERO)) {
                    continue;
                }

                var ledger = new MaterialLedger();
                ledger.syncFromReceiptItem(item);
                // 入库金额 = 结算数量 × 发票单价
                var inAmount = NumberUtil.mul(item.getSettledQty(), item.getInvoiceUnitPrice());
                ledger.ledgerIn(MaterialLedgerBizType.SETTLEMENT, item.getSettledQty(), inAmount,  settlement.getSettlementDate(), item);
                ledgerRepository.save(ledger);
            }
        }
    }

    /**
     * 撤销结算台账
     * <p>
     * 场景：采购结算撤销后，删除台账 <br>
     * 前置条件：台账无出库记录（已消耗物料不可撤销）
     * </p>
     */
    public void deleteLedgersForSettlement(MaterialPurchaseSettlement settlement, List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                ledgerRepository.findByReceiptItemId(item.getId()).ifPresent(ledger -> {
                    AssertionUtils.must( NumberUtil.isLessOrEqual(NumberUtil.nullToZero(ledger.getOutQty()), BigDecimal.ZERO),  "台账已有出库记录，无法撤销");
                    ledgerRepository.delete(ledger);
                });
            }
        }
    }

    // ==================== 物料出口出运台账 ====================

    /**
     * 创建物料出口出运台账
     * <p>
     * 场景：出运订舱提交（DRAFT → PENDING），货物类型为 MATERIAL，报关类型为 EXPORT <br>
     * 流程：获取出运委托 → 获取物料出运明细 → 创建台账 → 入库登记 → 保存
     * </p>
     */
    public void createLedgersForExport(DeliveryBooking booking) {
        AssertionUtils.must(booking != null, "出运订舱不能为空");
        AssertionUtils.must(booking.getGoodType() == DeliveryGoodType.MATERIAL, "货物类型必须为物料");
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
                    ledger.setSettledUnitPrice(receiptItem.getSettledUnitPrice());
                    ledger.setInvoiceUnitPrice(receiptItem.getInvoiceUnitPrice());
                }

                var qty = NumberUtil.nullToZero(shipment.getShipQuantity());
                var amount = NumberUtil.nullToZero(shipment.getTotalAmount());
                ledger.ledgerExport(MaterialLedgerBizType.EXPORT, qty, amount, businessDate,
                    booking.getId(), request.getId(), shipment.getId());
                ledgerRepository.save(ledger);
            }
        }
    }

    /**
     * 删除物料出口出运台账
     * <p>
     * 场景：出运订舱撤回（从 PENDING 状态撤回） <br>
     * 流程：根据出运订舱ID删除所有相关台账记录
     * </p>
     */
    public void deleteLedgersForExport(DeliveryBooking booking) {
        AssertionUtils.must(booking != null, "出运订舱不能为空");
        var ledgers = ledgerRepository.findByDeliveryBookingId(booking.getId());
        ledgerRepository.deleteAll(ledgers);
    }
}
