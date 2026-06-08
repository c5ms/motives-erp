package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrder;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderRepository;
import com.motiveschina.erp.domain.shipment.brokerage.ExportOrderStatus;
import com.motiveschina.erp.domain.core.model.GoodType;
import com.motiveschina.erp.domain.financial.material.*;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeRepository;
import com.motiveschina.erp.domain.financial.otherfee.OtherFeeSettlementFeeStatus;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlement;
import com.motiveschina.erp.domain.financial.settlement.PurchaseSettlementStatus;
import com.motiveschina.erp.domain.material.receive.MaterialReceipt;
import com.motiveschina.erp.domain.shipment.material.MaterialExport;
import com.motiveschina.erp.domain.core.constants.DomainConstants;
import com.motiveschina.erp.domain.core.model.BusinessMode;
import com.motiveschina.erp.domain.core.model.BuyerType;
import com.motiveschina.erp.domain.shipment.material.MaterialExportRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final ExportOrderRepository shipmentOrderRepository;
    private final MaterialExportRepository materialExportRepository;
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
                // 公式：入账金额（去税）= 结算数量 × 开票单价 ÷ (1 + taxRate/100)
                var taxRate = NumberUtil.nullToZero(inboundLedger.getTaxRate());
                var taxRateDecimal = taxRate.divide(BigDecimal.valueOf(100), DomainConstants.DECIMAL_SCALE, RoundingMode.HALF_UP);
                var unitPriceExcludingTax = taxRate.compareTo(BigDecimal.ZERO) > 0
                    ? NumberUtil.div(item.getInvoiceUnitPrice(), BigDecimal.ONE.add(taxRateDecimal))
                    : item.getInvoiceUnitPrice();
                var inAmount = NumberUtil.mul(item.getSettledQty(), unitPriceExcludingTax);
                inboundLedger.ledgerIn(MaterialInboundBizType.SETTLEMENT, item.getSettledQty(), inAmount, settlement.getSettlementDate(), item);

                var shipments = materialExportRepository.findByMaterialBatch_Id(item.getId());
                for (var shipment : shipments) {
                    var alreadyLedgerOut = inboundLedger.getTransactions().stream()
                        .filter(tx -> tx.getBizType() == MaterialInboundBizType.INTERNAL_TRANSFER)
                        .filter(tx -> tx.getDirection() == MaterialLedgerDirection.OUT)
                        .anyMatch(tx -> Objects.equals(tx.getMaterialExportId(), shipment.getId()));

                    // 规则：出口单已提交才进行成本台账出账转移
                    if (!alreadyLedgerOut && isExportOrderSubmitted(shipment.getExportOrderId())) {
                        var shipQty = NumberUtil.nullToZero(shipment.getExportQuantity());
                        // 规则：出账数量不超过台账余额，超出部分截断到0
                        var actualShipQty = NumberUtil.min(shipQty, inboundLedger.getBalanceQty());
                        // 成本台账出账转移
                        inboundLedger.ledgerOut(MaterialInboundBizType.INTERNAL_TRANSFER, actualShipQty, settlement.getSettlementDate(), null, shipment.getId());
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
     * 检查出口单是否已提交
     * <p>
     * 规则：出口单存在且状态为 SUBMITTED
     * </p>
     */
    private boolean isExportOrderSubmitted(Long exportOrderId) {
        if (exportOrderId == null) return false;
        var exportOrder = shipmentOrderRepository.findById(exportOrderId);
        return exportOrder.isPresent() && exportOrder.get().getStatus() == ExportOrderStatus.PENDING;
    }

    /**
     * 检查是否可创建内部交易台账
     * <p>
     * 规则：业务模式=国内采购出口 & 关务受理状态=生效 & 结算状态=生效 & 台账不存在
     * </p>
     */
    private boolean canCreateIntercompanyLedger(MaterialExport shipment) {
        if (shipment == null || shipment.getExportOrderId() == null) return false;

        // 规则：业务模式=国外生产物料出口（唯一产生内部交易的场景）
        var shipmentOrder = shipmentOrderRepository.require(shipment.getExportOrderId());
        var businessMode = shipmentOrder.getBusinessMode();
        if (businessMode != BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION) return false;

        // 规则：结算状态=生效（有结算单且状态为生效）
        var receiptItem = shipment.getMaterialBatch();
        if (receiptItem == null || receiptItem.getPurchaseSettlement() == null) return false;
        if (receiptItem.getPurchaseSettlement().getStatus() != PurchaseSettlementStatus.EFFECTIVE) return false;

        // 规则：台账不存在
        var existingLedger = intercompanyLedgerRepository.findByMaterialExportId(shipment.getId());
        return existingLedger.isEmpty();
    }

    /**
     * 出口单提交时创建内部交易台账
     * <p>
     * 场景：出口单提交时，已结算的物料出运创建台账
     * <br>
     * 规则：出口单状态=SUBMITTED & 货物类型=MATERIAL & 业务模式=国内采购出口 & 已结算
     * <br>
     * 流程：扣减成本台账 → 创建内部交易台账
     * </p>
     */
    public void createIntercompanyLedgerForExportOrder(ExportOrder exportOrder) {
        AssertionUtils.mustNotNull(exportOrder, "出口单不能为空");
        AssertionUtils.must(exportOrder.getStatus() == ExportOrderStatus.PENDING, "出口单状态必须为待处理");
        AssertionUtils.must(exportOrder.getGoodType() == GoodType.MATERIAL, "货物类型必须为物料");
        AssertionUtils.must(exportOrder.getBusinessMode() == BusinessMode.MATERIAL_EXPORT_FOR_PRODUCTION, "业务模式必须为国外生产物料出口");

        var shipments = materialExportRepository.findByExportOrderId(exportOrder.getId());
        if (CollUtil.isEmpty(shipments)) {
            return;
        }

        for (var shipment : shipments) {
            if (!canCreateIntercompanyLedgerForExportOrder(shipment)) continue;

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
                    var shipQty = NumberUtil.nullToZero(shipment.getExportQuantity());
                    // 规则：出账数量不超过台账余额，超出部分截断到0
                    var actualShipQty = NumberUtil.min(shipQty, inboundLedger.getBalanceQty());
                    inboundLedger.ledgerOut(MaterialInboundBizType.INTERNAL_TRANSFER, actualShipQty, businessDate, null, shipment.getId());
                    ledgerRepository.save(inboundLedger);
                });
            }

            // 创建内部交易台账
            buildIntercompanyLedgerForExportOrder(shipment, exportOrder, businessDate);
        }
    }

    /**
     * 检查是否可为出口单创建内部交易台账
     * <p>
     * 规则：结算状态=生效 & 台账不存在
     * </p>
     */
    private boolean canCreateIntercompanyLedgerForExportOrder(MaterialExport shipment) {
        if (shipment == null) return false;

        // 规则：结算状态=生效（有结算单且状态为生效）
        var receiptItem = shipment.getMaterialBatch();
        if (receiptItem == null || receiptItem.getPurchaseSettlement() == null) return false;
        if (receiptItem.getPurchaseSettlement().getStatus() != PurchaseSettlementStatus.EFFECTIVE) return false;

        // 规则：台账不存在
        var existingLedger = intercompanyLedgerRepository.findByMaterialExportId(shipment.getId());
        return existingLedger.isEmpty();
    }

    /**
     * 构建内部交易台账（出口单场景）
     * <p>
     * 规则：卖方=出口单卖方，买方=出口单买方，币种固定为USD
     * <br>
     * 公式：成本金额（美元）= 出运数量 × 清关单价（美元）
     * <br>
     * 公式：出口金额（美元）= 出运数量 × 报关单价（美元）
     * <br>
     * 公式：加价金额（美元）= 出口金额 - 成本金额
     * </p>
     */
    private void buildIntercompanyLedgerForExportOrder(MaterialExport shipment, ExportOrder exportOrder, LocalDate businessDate) {
        var ledger = new MaterialIntercompanyLedger();
        ledger.setSeller(exportOrder.getSeller());
        // 规则：只有 buyerType=COMPANY 时设置 ledger.setBuyer()
        if (exportOrder.getBuyerType() == BuyerType.COMPANY) {
            ledger.setBuyer(exportOrder.getBuyerCompany());
        }
        ledger.setMaterial(shipment.getMaterial());
        ledger.setSupplier(shipment.getSupplier());
        ledger.setCustomer(shipment.getCustomer());
        ledger.setStyle(shipment.getStyle());
        ledger.setPurchaseOrder(shipment.getPurchaseOrder());
        ledger.setMaterialBatch(shipment.getMaterialBatch());
        ledger.setExportOrderId(exportOrder.getId());
        ledger.setMaterialExportId(shipment.getId());

        var receiptItem = shipment.getMaterialBatch();
        if (receiptItem != null) {
            ledger.setFactory(receiptItem.getReceiveFactory());
            ledger.setBulkOrder(receiptItem.getBulkOrder());
            ledger.setProductionSchedule(receiptItem.getProductionSchedule());
        }

        var qty = NumberUtil.nullToZero(shipment.getExportQuantity());
        // 公式：成本金额（美元）= 出运数量 × 清关单价（美元）
        var clearanceUnitPrice = NumberUtil.nullToZero(shipment.getClearanceUnitPrice());
        var originalAmount = NumberUtil.mul(qty, clearanceUnitPrice);

        // 公式：出口金额（美元）= 出运数量 × 报关单价（美元）
        var customsUnitPrice = NumberUtil.nullToZero(shipment.getCustomsUnitPrice());
        var exportAmount = NumberUtil.mul(qty, customsUnitPrice);

        // 公式：加价金额（美元）= 出口金额 - 成本金额
        var markupAmount = NumberUtil.sub(exportAmount, originalAmount);

        ledger.setCurrency("USD");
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
                var shipments = materialExportRepository.findByMaterialBatch_Id(item.getId());
                for (var shipment : shipments) {
                    inboundLedger.cancelInternalTransferOut(shipment.getId());

                    intercompanyLedgerRepository.findByMaterialExportId(shipment.getId()).ifPresent(intercompanyLedger -> {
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
     * 撤销出口单对应的内部交易台账
     * <p>
     * 场景：出口单撤销
     * <br>
     * 规则：有台账才撤销，无台账则跳过 & 台账无出账记录
     * <br>
     * 流程：删除跨公司台账 → 撤销成本台账出账记录
     * </p>
     */
    public void deleteIntercompanyLedgerForExportOrder(ExportOrder exportOrder) {
        AssertionUtils.mustNotNull(exportOrder, "出口单不能为空");

        var shipments = materialExportRepository.findByExportOrderId(exportOrder.getId());
        if (CollUtil.isEmpty(shipments)) {
            return;
        }

        for (var shipment : shipments) {
            // 步骤1：删除 MaterialIntercompanyLedger（如果存在）
            var ledgerOpt = intercompanyLedgerRepository.findByMaterialExportId(shipment.getId());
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
