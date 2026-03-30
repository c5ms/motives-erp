package com.motiveschina.erp.application.service.manager;

import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class MaterialPurchaseReceiptManager {

    private final MaterialPurchaseReceiptItemRepository receiptItemRepository;

    @Transactional(rollbackFor = Exception.class)
    public void calculateReceiptInvoicedAmount(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null || matchItem.getMaterialPurchaseReceiptItemId() == null) {
            return;
        }
        var receiptItem = receiptItemRepository.findById(matchItem.getMaterialPurchaseReceiptItemId()).orElse(null);
        if (receiptItem == null) {
            return;
        }

        BigDecimal invoiced = BigDecimal.ZERO;
        List<com.motiveschina.erp.domain.financial.InvoiceUsageDetail> details = matchItem.getInvoiceDetails();
        if (details != null) {
            for (var d : details) {
                if (d == null || d.getUsedAmountWithTax() == null) {
                    continue;
                }
                invoiced = invoiced.add(d.getUsedAmountWithTax());
            }
        }

        receiptItem.setInvoicedAmount(invoiced);
        BigDecimal settled = Objects.requireNonNullElse(receiptItem.getSettledAmount(), BigDecimal.ZERO);
        if (invoiced.compareTo(BigDecimal.ZERO) == 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
        } else if (invoiced.compareTo(settled) == 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.FULL);
        } else if (invoiced.compareTo(BigDecimal.ZERO) > 0 && invoiced.compareTo(settled) < 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.PARTIAL);
        } else if (invoiced.compareTo(settled) > 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.FULL);
        } else {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
        }
        receiptItemRepository.save(receiptItem);
    }
}

