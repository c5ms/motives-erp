package com.motiveschina.erp.application.service.manager;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetailRepository;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetailRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptInvoiceStatus;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceManager {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceUsageDetailRepository invoiceUsageDetailRepository;
    private final InvoiceReceiptUsageDetailRepository invoiceReceiptUsageDetailRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;

    @Transactional(rollbackFor = Exception.class)
    public void calculateInvoiceSurplusAmount(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null) {
            return;
        }
        var invoiceIds = extractInvoiceIds(matchItem);
        refreshSurplusAmountByInvoiceIds(invoiceIds);
    }

    @Transactional(rollbackFor = Exception.class)
    public void refreshSurplusAmountByInvoiceIds(Collection<Long> invoiceIds) {
        if (invoiceIds == null || invoiceIds.isEmpty()) {
            return;
        }
        var normIds = invoiceIds.stream().filter(Objects::nonNull).distinct().toList();
        if (normIds.isEmpty()) {
            return;
        }

        var usageDetails = invoiceUsageDetailRepository.findAllByInvoiceIdIn(normIds);
        Map<Long, List<InvoiceReceiptUsageDetail>> byInvoiceId = new HashMap<>();
        for (InvoiceUsageDetail d : usageDetails) {
            if (d == null || d.getInvoiceId() == null || d.getMatchItem() == null) {
                continue;
            }
            if (d.getUsedAmountWithTax() == null || d.getUsedAmountWithTax().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            byInvoiceId.computeIfAbsent(d.getInvoiceId(), x -> new ArrayList<>()).add(toReceiptUsage(d));
        }
        var matchedAmountByInvoiceId = summarizeMatchedAmount(usageDetails);

        var invoices = invoiceRepository.findAllById(normIds);
        var invoiceById = invoices.stream()
            .filter(x -> x != null && x.getId() != null)
            .collect(Collectors.toMap(Invoice::getId, x -> x, (a, b) -> a));
        for (var invoice : invoices) {
            if (invoice == null || invoice.getId() == null) {
                continue;
            }
            invoice.setMatchedAmount(matchedAmountByInvoiceId.getOrDefault(invoice.getId(), BigDecimal.ZERO));
            invoice.tidyAmounts();
        }

        invoiceReceiptUsageDetailRepository.deleteAllByInvoiceIdIn(normIds);
        List<InvoiceReceiptUsageDetail> allReceiptUsages = byInvoiceId.values().stream().flatMap(List::stream).toList();
        if (!allReceiptUsages.isEmpty()) {
            for (InvoiceReceiptUsageDetail d : allReceiptUsages) {
                if (d == null || d.getInvoice() == null || d.getInvoice().getId() == null) {
                    continue;
                }
                d.setInvoice(invoiceById.get(d.getInvoice().getId()));
            }
            invoiceReceiptUsageDetailRepository.saveAll(
                allReceiptUsages.stream().filter(x -> x != null && x.getInvoice() != null).toList()
            );
        }

        invoiceRepository.saveAll(invoices);
    }

    /**
     * 计算收货明细的发票匹配金额和状态
     * 1. 汇总发票使用明细的金额
     * 2. 更新收货明细的发票金额
     * 3. 根据匹配金额判断发票状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void calculateReceiptInvoicedAmount(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null || matchItem.getMaterialPurchaseReceiptItemId() == null) {
            return;
        }
        var receiptItem = materialPurchaseReceiptItemRepository.findById(matchItem.getMaterialPurchaseReceiptItemId()).orElse(null);
        if (receiptItem == null) {
            return;
        }

        BigDecimal invoiced = BigDecimal.ZERO;
        var details = matchItem.getInvoiceDetails();
        if (details != null) {
            for (var d : details) {
                if (d == null || d.getUsedAmountWithTax() == null) {
                    continue;
                }
                invoiced = invoiced.add(d.getUsedAmountWithTax());
            }
        }

        receiptItem.setInvoicedAmount(invoiced);
        var settled = Objects.requireNonNullElse(receiptItem.getSettledAmount(), BigDecimal.ZERO);

        if (invoiced.compareTo(BigDecimal.ZERO) <= 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
        } else if (invoiced.compareTo(settled) >= 0) {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.FULL);
        } else {
            receiptItem.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.PARTIAL);
        }

        materialPurchaseReceiptItemRepository.save(receiptItem);
    }

    private static Map<Long, BigDecimal> summarizeMatchedAmount(List<InvoiceUsageDetail> usageDetails) {
        Map<Long, BigDecimal> matchedAmountByInvoiceId = new HashMap<>();
        if (usageDetails == null || usageDetails.isEmpty()) {
            return matchedAmountByInvoiceId;
        }
        for (var detail : usageDetails) {
            if (detail == null || detail.getInvoiceId() == null) {
                continue;
            }
            if (detail.getUsedAmountWithTax() == null || detail.getUsedAmountWithTax().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            var current = matchedAmountByInvoiceId.getOrDefault(detail.getInvoiceId(), BigDecimal.ZERO);
            matchedAmountByInvoiceId.put(detail.getInvoiceId(), NumberUtil.add(current, detail.getUsedAmountWithTax()));
        }
        return matchedAmountByInvoiceId;
    }

    private static List<Long> extractInvoiceIds(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null || matchItem.getInvoiceDetails() == null || matchItem.getInvoiceDetails().isEmpty()) {
            return List.of();
        }
        return matchItem.getInvoiceDetails().stream()
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
    }

    private static InvoiceReceiptUsageDetail toReceiptUsage(InvoiceUsageDetail usageDetail) {
        var item = usageDetail.getMatchItem();
        var u = new InvoiceReceiptUsageDetail();
        var invoice = new Invoice();
        invoice.setId(usageDetail.getInvoiceId());
        u.setInvoice(invoice);
        u.setMaterialPurchaseSettlementId(item.getMaterialPurchaseSettlementId());
        u.setMaterialPurchaseReceiptId(item.getMaterialPurchaseReceiptId());
        u.setMaterialPurchaseReceiptItemId(item.getMaterialPurchaseReceiptItemId());
        u.setUsedAmountWithTax(usageDetail.getUsedAmountWithTax());
        return u;
    }
}

