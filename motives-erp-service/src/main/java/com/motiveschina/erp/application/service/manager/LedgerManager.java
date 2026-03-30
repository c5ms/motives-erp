package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedger;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceipt;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import com.motiveschina.erp.domain.settlement.MaterialPurchaseSettlement;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class LedgerManager {

    private final MaterialLedgerRepository ledgerRepository;
    private final InvoiceRepository invoiceRepository;

    public void createLedgersForSettlement(MaterialPurchaseSettlement settlement,
            List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");
        AssertionUtils.must(receipts != null && !receipts.isEmpty(), "收料单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                if (item.getSettledQty() == null ||
                    item.getSettledQty().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                var ledger = new MaterialLedger();
                ledger.syncFromReceiptItem(item);
                ledger.ledgerIn(
                    MaterialLedgerBizType.SETTLEMENT,
                    item.getSettledQty(),
                    NumberUtil.mul(item.getSettledQty(), item.getInvoiceUnitPrice()),
                    settlement.getSettlementDate(),
                    item
                );
                ledgerRepository.save(ledger);
            }
        }
    }

    public void deleteLedgersForSettlement(MaterialPurchaseSettlement settlement,
            List<MaterialPurchaseReceipt> receipts) {
        AssertionUtils.must(settlement != null, "结算单不能为空");

        for (var receipt : receipts) {
            for (var item : receipt.getItems()) {
                ledgerRepository.findByReceiptItemId(item.getId()).ifPresent(ledger -> {
                    AssertionUtils.must(
                        ledger.getOutQty() == null ||
                        ledger.getOutQty().compareTo(BigDecimal.ZERO) <= 0,
                        "台账已有出库记录，无法撤销"
                    );
                    ledgerRepository.delete(ledger);
                });
            }
        }
    }

    public void syncInvoiceInfoFromMatch(Long receiptItemId, List<Long> invoiceIds, BigDecimal invoicedAmount) {
        if (receiptItemId == null) return;

        var ledger = ledgerRepository.findByReceiptItemId(receiptItemId).orElse(null);
        if (ledger == null) return;

        if (invoiceIds == null || invoiceIds.isEmpty()) {
            ledger.setInvoiceNos(List.of());
            ledger.setInvoicedAmount(BigDecimal.ZERO);
            ledger.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
            ledgerRepository.save(ledger);
            return;
        }

        var invoices = invoiceRepository.findAllById(invoiceIds);
        var invoiceNos = invoices.stream()
            .filter(Objects::nonNull)
            .map(Invoice::getInvoiceNo)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());

        var settledAmount = ledger.getInAmount();
        var invoiceStatus = determineInvoiceStatus(invoicedAmount, settledAmount);

        ledger.setInvoiceNos(invoiceNos);
        ledger.setInvoicedAmount(invoicedAmount != null ? invoicedAmount : BigDecimal.ZERO);
        ledger.setInvoiceStatus(invoiceStatus);
        ledgerRepository.save(ledger);
    }

    public void clearInvoiceInfo(Long receiptItemId) {
        if (receiptItemId == null) return;

        var ledger = ledgerRepository.findByReceiptItemId(receiptItemId).orElse(null);
        if (ledger == null) return;

        ledger.setInvoiceNos(List.of());
        ledger.setInvoicedAmount(BigDecimal.ZERO);
        ledger.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
        ledgerRepository.save(ledger);
    }

    private MaterialPurchaseReceiptInvoiceStatus determineInvoiceStatus(BigDecimal invoicedAmount, BigDecimal settledAmount) {
        if (invoicedAmount == null || invoicedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return MaterialPurchaseReceiptInvoiceStatus.NONE;
        }
        if (settledAmount == null || settledAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return MaterialPurchaseReceiptInvoiceStatus.NONE;
        }
        if (NumberUtil.sub(invoicedAmount, settledAmount).abs().compareTo(BigDecimal.valueOf(0.01)) <= 0) {
            return MaterialPurchaseReceiptInvoiceStatus.FULL;
        }
        return MaterialPurchaseReceiptInvoiceStatus.PARTIAL;
    }
}