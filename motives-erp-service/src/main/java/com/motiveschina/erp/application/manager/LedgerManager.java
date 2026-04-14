package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 台账管理器
 * 职责：采购结算台账的创建与撤销
 */
@Component
@RequiredArgsConstructor
public class LedgerManager {

    private final MaterialLedgerRepository ledgerRepository;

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
}