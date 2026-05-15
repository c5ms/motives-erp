package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBooking;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingStatus;
import com.motiveschina.erp.domain.core.model.DeliveryTradeMode;
import com.motiveschina.erp.domain.delivery.request.DeliveryRequestRepository;
import com.motiveschina.erp.domain.core.model.DeliveryGoodType;
import com.motiveschina.erp.domain.financial.material.*;
import com.motiveschina.erp.domain.financial.otherfee.OtherFee;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.material.shipment.MaterialShipment;
import com.motiveschina.erp.domain.material.shipment.MaterialShipmentRepository;
import com.motiveschina.erp.domain.core.model.BusinessMode;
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
 * 职责：物料成本台账和内部交易台账的创建、撤销、转移协调
 * <br>
 * 场景：结算生效时创建台账，订舱撤销时删除台账
 * </p>
 */
@Component
@RequiredArgsConstructor
public class LedgerManager {

    private final MaterialInboundLedgerRepository ledgerRepository;
    private final MaterialIntercompanyLedgerRepository intercompanyLedgerRepository;
    private final DeliveryRequestRepository deliveryRequestRepository;
    private final DeliveryBookingRepository deliveryBookingRepository;
    private final MaterialShipmentRepository materialShipmentRepository;
    private final OtherFeeRepository otherFeeRepository;

    /**
     * 创建结算台账
     * <p>
     * 场景：采购结算生效
     * <br>
     * 规则：结算数量>0 创建成本台账 & 业务模式=国内采购出口 创建内部交易台账 & 同一出运只出账一次
     * <br>
     * 公式：成本台账入账金额 = 结算数量 × 开票单价
     * <br>
     * 公式：内部交易台账成本金额 = 出运数量 × 开票单价
     * <br>
     * 公式：内部交易台账出口金额 = 出运数量 × 报关单价
     * <br>
     * 公式：内部交易台账加价金额 = 出口金额 - 成本金额
     * </p>
     */
    public void createLedgersForSettlement(PurchaseSettlement settlement, List<MaterialReceipt> receipts) {
        AssertionUtils.mustNotNull(settlement, "结算单不能为空");
        AssertionUtils.must(CollUtil.isNotEmpty(receipts), "收料单不能为空");

        // 1. 更新关联费用状态为已生效
        updateIncludedOtherFeesStatus(settlement);

        // 2. 创建成本台账和内部交易台账
        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(item.getSettledQty()), BigDecimal.ZERO)) {
                    continue;
                }

                var inboundLedger = new MaterialInboundLedger();
                inboundLedger.syncFromMaterialBatch(item);
                // 公式：成本台账入账金额 = 结算数量 × 开票单价（基本单位单价）
                var inAmount = NumberUtil.mul(item.getSettledQty(), item.getInvoiceUnitPrice());
                inboundLedger.ledgerIn(MaterialInboundBizType.SETTLEMENT, item.getSettledQty(), inAmount, settlement.getSettlementDate(), item);

                var shipments = materialShipmentRepository.findByMaterialBatch_Id(item.getId());
                for (var shipment : shipments) {
                    if (!canCreateIntercompanyLedger(shipment)) continue;

                    var deliveryRequest = deliveryRequestRepository.require(shipment.getDeliveryRequestId(), "出运委托不存在");
                    var booking = deliveryBookingRepository.require(deliveryRequest.getDeliveryBookingId(), "订舱单不存在");

                    var alreadyLedgerOut = inboundLedger.getTransactions().stream()
                        .filter(tx -> tx.getBizType() == MaterialInboundBizType.INTERNAL_TRANSFER)
                        .filter(tx -> tx.getDirection() == MaterialLedgerDirection.OUT)
                        .anyMatch(tx -> Objects.equals(tx.getMaterialShipmentId(), shipment.getId()));

                    if (!alreadyLedgerOut) {
                        var shipQty = NumberUtil.nullToZero(shipment.getShipQuantity());
                        // 成本台账出账转移
                        inboundLedger.ledgerOut(MaterialInboundBizType.INTERNAL_TRANSFER, shipQty, settlement.getSettlementDate(), null, shipment.getId());

                        // 创建内部交易台账
                        buildIntercompanyLedger(shipment, booking, deliveryRequest.getId(), settlement.getSettlementDate());
                    }
                }

                ledgerRepository.save(inboundLedger);
            }
        }
    }

    /**
     * 更新关联费用状态为已生效
     * <p>
     * 规则：结算生效，关联费用状态变为已生效
     * </p>
     */
    private void updateIncludedOtherFeesStatus(PurchaseSettlement settlement) {
        var otherFeeIds = settlement.getOtherFeeIds();
        if (CollUtil.isEmpty(otherFeeIds)) {
            return;
        }

        var otherFees = otherFeeRepository.findByIdIn(otherFeeIds);
        for (var otherFee : otherFees) {
            // 规则：结算生效，关联费用状态变为已生效
            otherFee.setSettlementFeeStatus(OtherFeeSettlementFeeStatus.ASSOCIATED_EFFECTIVE);
            otherFeeRepository.save(otherFee);
        }
    }

    /**
     * 检查是否可创建内部交易台账
     * <p>
     * 规则：业务模式=国内采购出口 & 订舱状态=生效 & 台账不存在
     * </p>
     */
    private boolean canCreateIntercompanyLedger(MaterialShipment shipment) {
        if (shipment == null || shipment.getDeliveryRequestId() == null) return false;

        var deliveryRequest = deliveryRequestRepository.findById(shipment.getDeliveryRequestId()).orElse(null);
        if (deliveryRequest == null) return false;

        // 规则：业务模式=国内采购出口（唯一产生内部交易的场景）
        if (deliveryRequest.getBusinessMode() != BusinessMode.DOMESTIC_PURCHASE_EXPORT) return false;

        // 规则：订舱状态=生效
        if (deliveryRequest.getDeliveryBookingId() == null) return false;
        var booking = deliveryBookingRepository.findById(deliveryRequest.getDeliveryBookingId()).orElse(null);
        if (booking == null || booking.getStatus() != DeliveryBookingStatus.EFFECTIVE) return false;

        // 规则：台账不存在
        var existingLedger = intercompanyLedgerRepository.findByMaterialShipmentId(shipment.getId());
        return existingLedger.isEmpty();
    }

    /**
     * 订舱提交时创建内部交易台账
     * <p>
     * 场景：先结算生效，后订舱提交
     * <br>
     * 规则：结算已生效 & 订舱状态=EFFECTIVE & 业务模式=国内采购出口
     * <br>
     * 流程：扣减成本台账 → 创建内部交易台账
     * </p>
     */
    public void createIntercompanyLedgerForBooking(DeliveryBooking booking) {
        AssertionUtils.mustNotNull(booking, "出运订舱不能为空");
        AssertionUtils.must(booking.getStatus() == DeliveryBookingStatus.EFFECTIVE, "订舱状态必须为生效");
        AssertionUtils.must(booking.getGoodType() == DeliveryGoodType.MATERIAL, "货物类型必须为物料");
        AssertionUtils.must(booking.getTradeMode() == DeliveryTradeMode.EXPORT, "报关类型必须为出口");

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        if (CollUtil.isEmpty(requests)) {
            return;
        }

        for (var request : requests) {
            var shipments = materialShipmentRepository.findByDeliveryRequestId(request.getId());
            for (var shipment : shipments) {
                if (!canCreateIntercompanyLedger(shipment)) continue;

                var deliveryRequest = deliveryRequestRepository.require(shipment.getDeliveryRequestId(), "出运委托不存在");

                var receiptItem = shipment.getMaterialBatch();
                final LocalDate businessDate;
                if (receiptItem != null && receiptItem.getPurchaseSettlement() != null) {
                    businessDate = receiptItem.getPurchaseSettlement().getSettlementDate();
                } else {
                    businessDate = LocalDate.now();
                }

                // 扣减成本台账
                if (receiptItem != null) {
                    ledgerRepository.findByMaterialBatchId(receiptItem.getId()).ifPresent(inboundLedger -> {
                        var shipQty = NumberUtil.nullToZero(shipment.getShipQuantity());
                        inboundLedger.ledgerOut(MaterialInboundBizType.INTERNAL_TRANSFER, shipQty, businessDate, null, shipment.getId());
                        ledgerRepository.save(inboundLedger);
                    });
                }

                // 创建内部交易台账
                buildIntercompanyLedger(shipment, booking, deliveryRequest.getId(), businessDate);
            }
        }
    }

    /**
     * 构建内部交易台账
     * <p>
     * 规则：卖方=订舱卖方，买方=订舱买方，币种=订舱币种或合同币种
     * <br>
     * 公式：成本金额 = 出运数量 × 开票单价
     * <br>
     * 公式：出口金额 = 出运数量 × 报关单价
     * <br>
     * 公式：加价金额 = 出口金额 - 成本金额
     * </p>
     */
    private void buildIntercompanyLedger(MaterialShipment shipment, DeliveryBooking booking, Long deliveryRequestId, LocalDate businessDate) {

        var ledger = new MaterialIntercompanyLedger();
        ledger.setSeller(booking.getSellers());
        ledger.setBuyer(booking.getBuyer());
        ledger.setMaterial(shipment.getMaterial());
        ledger.setSupplier(shipment.getSupplier());
        ledger.setCustomer(shipment.getCustomer());
        ledger.setStyle(shipment.getStyle());
        ledger.setPurchaseOrder(shipment.getPurchaseOrder());
        ledger.setMaterialBatch(shipment.getMaterialBatch());
        ledger.setDeliveryRequestId(deliveryRequestId);
        ledger.setMaterialShipmentId(shipment.getId());

        var receiptItem = shipment.getMaterialBatch();
        if (receiptItem != null) {
            ledger.setFactory(receiptItem.getReceiveFactory());
            ledger.setBulkOrder(receiptItem.getBulkOrder());
            ledger.setProductionSchedule(receiptItem.getProductionSchedule());
        }

        var qty = NumberUtil.nullToZero(shipment.getShipQuantity());
        // 公式：成本金额 = 出运数量 × 开票单价（基本单位单价）
        var invoiceUnitPrice = receiptItem != null ? NumberUtil.nullToZero(receiptItem.getInvoiceUnitPrice()) : BigDecimal.ZERO;
        var originalAmount = NumberUtil.mul(qty, invoiceUnitPrice);

        // 公式：出口金额 = 出运数量 × 报关单价（基本单位单价）
        var customsUnitPrice = NumberUtil.nullToZero(shipment.getCustomsUnitPrice());
        var exportAmount = NumberUtil.mul(qty, customsUnitPrice);

        // 公式：加价金额 = 出口金额 - 成本金额
        var markupAmount = NumberUtil.sub(exportAmount, originalAmount);

        var currency = booking.getCurrency();
        if (currency == null && shipment.getPurchaseOrder() != null) {
            currency = shipment.getPurchaseOrder().getCurrency();
        }
        ledger.setCurrency(currency);
        ledger.setTransferDate(businessDate);
        ledger.ledgerIn(MaterialIntercompanyBizType.MATERIAL_SHIPMENT, qty, originalAmount, markupAmount, businessDate);
        intercompanyLedgerRepository.save(ledger);
    }

    /**
     * 撤销结算台账
     * <p>
     * 场景：采购结算撤销
     * <br>
     * 流程：撤销出账记录 → 删除内部交易台账 → 删除成本台账
     * <br>
     * 规则：成本台账无出账记录 & 内部交易台账无出账记录
     * </p>
     */
    public void deleteLedgersForSettlement(PurchaseSettlement settlement, List<MaterialReceipt> receipts) {
        AssertionUtils.mustNotNull(settlement, "结算单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                var inboundLedgerOpt = ledgerRepository.findByMaterialBatchId(item.getId());
                if (inboundLedgerOpt.isEmpty()) continue;

                var inboundLedger = inboundLedgerOpt.get();

                // 步骤1：撤销所有关联的出账记录（还原余额）
                var shipments = materialShipmentRepository.findByMaterialBatch_Id(item.getId());
                for (var shipment : shipments) {
                    inboundLedger.cancelInternalTransferOut(shipment.getId());

                    intercompanyLedgerRepository.findByMaterialShipmentId(shipment.getId()).ifPresent(intercompanyLedger -> {
                        AssertionUtils.must(NumberUtil.isLessOrEqual(NumberUtil.nullToZero(intercompanyLedger.getOutQty()), BigDecimal.ZERO), "跨公司台账已有出账记录，无法撤销");
                        intercompanyLedgerRepository.delete(intercompanyLedger);
                    });
                }

                // 步骤2：检查并删除成本台账（余额已还原）
                AssertionUtils.must(NumberUtil.isLessOrEqual(NumberUtil.nullToZero(inboundLedger.getOutQty()), BigDecimal.ZERO), "台账已有出库记录，无法撤销");
                ledgerRepository.delete(inboundLedger);
            }
        }
    }

    /**
     * 撤销订舱对应的内部交易台账
     * <p>
     * 场景：出运订舱撤回
     * <br>
     * 规则：有台账才撤销，无台账则跳过
     * <br>
     * 注意：撤销出账记录不依赖内部交易台账是否存在
     * </p>
     */
    public void deleteIntercompanyLedgerForBooking(DeliveryBooking booking) {
        AssertionUtils.mustNotNull(booking, "出运订舱不能为空");

        var requests = deliveryRequestRepository.findByDeliveryBookingId(booking.getId());
        if (CollUtil.isEmpty(requests)) {
            return;
        }

        for (var request : requests) {
            var shipments = materialShipmentRepository.findByDeliveryRequestId(request.getId());
            for (var shipment : shipments) {
                // 步骤1：删除 MaterialIntercompanyLedger（如果存在）
                var ledgerOpt = intercompanyLedgerRepository.findByMaterialShipmentId(shipment.getId());
                if (ledgerOpt.isPresent()) {
                    var intercompanyLedger = ledgerOpt.get();
                    AssertionUtils.must(NumberUtil.isLessOrEqual(NumberUtil.nullToZero(intercompanyLedger.getOutQty()), BigDecimal.ZERO),
                        "跨公司台账已有出账记录，无法撤回");
                    intercompanyLedgerRepository.delete(intercompanyLedger);
                }

                // 步骤2：撤销成本台账的出账记录（不依赖 MaterialIntercompanyLedger 是否存在）
                var receiptItem = shipment.getMaterialBatch();
                if (receiptItem != null) {
                    ledgerRepository.findByMaterialBatchId(receiptItem.getId()).ifPresent(inboundLedger -> {
                        inboundLedger.cancelInternalTransferOut(shipment.getId());
                        ledgerRepository.save(inboundLedger);
                    });
                }
            }
        }
    }
}
