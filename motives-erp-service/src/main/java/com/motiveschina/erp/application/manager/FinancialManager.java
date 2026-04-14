package com.motiveschina.erp.application.manager;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceReceiptUsageDetailRepository;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetail;
import com.motiveschina.erp.domain.financial.InvoiceUsageDetailRepository;
import com.motiveschina.erp.domain.ledger.MaterialLedgerRepository;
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

/**
 * 财务管理器
 * 职责：发票剩余金额计算、收料明细开票状态判定、台账发票信息同步
 */
@Component
@RequiredArgsConstructor
public class FinancialManager {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceUsageDetailRepository invoiceUsageDetailRepository;
    private final InvoiceReceiptUsageDetailRepository invoiceReceiptUsageDetailRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final MaterialLedgerRepository ledgerRepository;

    // ==================== 发票剩余金额计算 ====================

    /**
     * 刷新单个匹配项关联发票的剩余金额
     * <p>
     * 场景：发票匹配项变更后，刷新关联发票的已匹配金额和剩余金额
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public void refreshInvoiceSurplusAmount(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null) return;
        var invoiceIds = extractInvoiceIds(matchItem);
        refreshSurplusAmountByInvoiceIds(invoiceIds);
    }

    /**
     * 刷新指定发票的剩余金额
     * <p>
     * 流程：查询使用明细 → 计算匹配金额 → 更新发票 → 保存使用明细快照
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public void refreshSurplusAmountByInvoiceIds(Collection<Long> invoiceIds) {
        if (CollUtil.isEmpty(invoiceIds)) return;
        var normIds = invoiceIds.stream().filter(Objects::nonNull).distinct().toList();
        if (normIds.isEmpty()) return;

        // 1. 查询发票使用明细
        var usageDetails = invoiceUsageDetailRepository.findAllByInvoiceIdIn(normIds);
        Map<Long, List<InvoiceReceiptUsageDetail>> byInvoiceId = new HashMap<>();
        for (InvoiceUsageDetail d : usageDetails) {
            if (d == null || d.getInvoiceId() == null || d.getMatchItem() == null) continue;
            if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(d.getUsedAmountWithTax()), BigDecimal.ZERO)) continue;
            byInvoiceId.computeIfAbsent(d.getInvoiceId(), x -> new ArrayList<>()).add(toReceiptUsage(d));
        }

        // 2. 计算每张发票的已匹配金额
        var matchedAmountByInvoiceId = summarizeMatchedAmount(usageDetails);

        // 3. 更新发票金额
        var invoices = invoiceRepository.findAllById(normIds);
        var invoiceById = invoices.stream()
            .filter(x -> x != null && x.getId() != null)
            .collect(Collectors.toMap(Invoice::getId, x -> x, (a, b) -> a));
        for (var invoice : invoices) {
            if (invoice == null || invoice.getId() == null) continue;
            invoice.setMatchedAmount(matchedAmountByInvoiceId.getOrDefault(invoice.getId(), BigDecimal.ZERO));
            invoice.tidyAmounts();
        }

        // 4. 清理并保存使用明细快照
        invoiceReceiptUsageDetailRepository.deleteAllByInvoiceIdIn(normIds);
        List<InvoiceReceiptUsageDetail> allReceiptUsages = byInvoiceId.values().stream().flatMap(List::stream).toList();
        if (!allReceiptUsages.isEmpty()) {
            for (InvoiceReceiptUsageDetail d : allReceiptUsages) {
                if (d == null || d.getInvoice() == null || d.getInvoice().getId() == null) continue;
                d.setInvoice(invoiceById.get(d.getInvoice().getId()));
            }
            invoiceReceiptUsageDetailRepository.saveAll(
                allReceiptUsages.stream().filter(x -> x != null && x.getInvoice() != null).toList()
            );
        }

        invoiceRepository.saveAll(invoices);
    }

    // ==================== 收料明细开票状态计算 ====================

    /**
     * 计算收料明细的开票金额和状态
     * <p>
     * 流程：累计开票金额 → 确定开票状态 → 更新收料明细
     * </p>
     */
    @Transactional(rollbackFor = Exception.class)
    public void calculateReceiptInvoicedAmount(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null || matchItem.getMaterialPurchaseReceiptItemId() == null) return;
        var receiptItem = materialPurchaseReceiptItemRepository.findById(matchItem.getMaterialPurchaseReceiptItemId()).orElse(null);
        if (receiptItem == null) return;

        // 累计开票金额
        BigDecimal invoiced = BigDecimal.ZERO;
        var details = matchItem.getInvoiceDetails();
        if (details != null) {
            for (var d : details) {
                if (d == null || d.getUsedAmountWithTax() == null) continue;
                invoiced = NumberUtil.add(invoiced, d.getUsedAmountWithTax());
            }
        }

        // 确定开票状态
        receiptItem.setInvoicedAmount(invoiced);
        var settled = NumberUtil.nullToZero(receiptItem.getSettledAmount());
        receiptItem.setInvoiceStatus(determineInvoiceStatus(invoiced, settled));

        materialPurchaseReceiptItemRepository.save(receiptItem);
    }

    // ==================== 台账发票信息同步 ====================

    /**
     * 同步台账发票信息（从匹配生效）
     * <p>
     * 场景：发票匹配生效后，将发票号、开票金额同步到台账
     * <br>
     * 流程：查询台账 → 查询发票号列表 → 确定开票状态 → 更新台账
     * </p>
     */
    public void syncInvoiceInfoFromMatch(Long receiptItemId, List<Long> invoiceIds, BigDecimal invoicedAmount) {
        if (receiptItemId == null) return;

        var ledger = ledgerRepository.findByReceiptItemId(receiptItemId).orElse(null);
        if (ledger == null) return;

        if (CollUtil.isEmpty(invoiceIds)) {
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
        ledger.setInvoicedAmount(NumberUtil.nullToZero(invoicedAmount));
        ledger.setInvoiceStatus(invoiceStatus);
        ledgerRepository.save(ledger);
    }

    /**
     * 清除台账发票信息（从匹配撤销）
     * <p>
     * 场景：发票匹配撤销后，清除台账的发票号、开票金额
     * </p>
     */
    public void clearInvoiceInfo(Long receiptItemId) {
        if (receiptItemId == null) return;

        var ledger = ledgerRepository.findByReceiptItemId(receiptItemId).orElse(null);
        if (ledger == null) return;

        ledger.setInvoiceNos(List.of());
        ledger.setInvoicedAmount(BigDecimal.ZERO);
        ledger.setInvoiceStatus(MaterialPurchaseReceiptInvoiceStatus.NONE);
        ledgerRepository.save(ledger);
    }

    // ==================== 私有方法（内部实现） ====================

    /**
     * 汇总每张发票的已匹配金额
     */
    private static Map<Long, BigDecimal> summarizeMatchedAmount(List<InvoiceUsageDetail> usageDetails) {
        Map<Long, BigDecimal> matchedAmountByInvoiceId = new HashMap<>();
        if (CollUtil.isEmpty(usageDetails)) return matchedAmountByInvoiceId;
        for (var detail : usageDetails) {
            if (detail == null || detail.getInvoiceId() == null) continue;
            if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(detail.getUsedAmountWithTax()), BigDecimal.ZERO)) continue;
            var current = matchedAmountByInvoiceId.getOrDefault(detail.getInvoiceId(), BigDecimal.ZERO);
            matchedAmountByInvoiceId.put(detail.getInvoiceId(), NumberUtil.add(current, detail.getUsedAmountWithTax()));
        }
        return matchedAmountByInvoiceId;
    }

    /**
     * 提取匹配项关联的发票ID列表
     */
    private static List<Long> extractInvoiceIds(InvoiceMatchRequestItem matchItem) {
        if (matchItem == null || CollUtil.isEmpty(matchItem.getInvoiceDetails())) return List.of();
        return matchItem.getInvoiceDetails().stream()
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
    }

    /**
     * 转换使用明细为收料使用明细快照
     */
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

    /**
     * 确定开票状态
     * <p>
     * 规则：
     * <ul>
     *   <li>开票金额 ≤ 0 或 结算金额 ≤ 0 → NONE</li>
     *   <li>开票金额 ≈ 结算金额（误差≤0.01） → FULL</li>
     *   <li>其他情况 → PARTIAL</li>
     * </ul>
     * </p>
     */
    private MaterialPurchaseReceiptInvoiceStatus determineInvoiceStatus(BigDecimal invoicedAmount, BigDecimal settledAmount) {
        if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(invoicedAmount), BigDecimal.ZERO)) {
            return MaterialPurchaseReceiptInvoiceStatus.NONE;
        }
        if (NumberUtil.isLessOrEqual(NumberUtil.nullToZero(settledAmount), BigDecimal.ZERO)) {
            return MaterialPurchaseReceiptInvoiceStatus.NONE;
        }
        // 规则：开票金额 ≈ 结算金额（误差≤0.01元）视为全额开票
        if (NumberUtil.sub(invoicedAmount, settledAmount).abs().compareTo(BigDecimal.valueOf(0.01)) <= 0) {
            return MaterialPurchaseReceiptInvoiceStatus.FULL;
        }
        return MaterialPurchaseReceiptInvoiceStatus.PARTIAL;
    }
}