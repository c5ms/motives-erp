package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvoiceMatchRequestConverter;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.query.InvoiceMatchRequestQuery;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequest;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestRepository;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestStatus;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.financial.SettlementRequestItem;
import com.motiveschina.erp.domain.financial.SettlementRequestItemRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContract;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractEntryRepository;
import com.motiveschina.erp.domain.material.purchase.MaterialPurchaseContractRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceMatchRequestService {

    private final InvoiceMatchRequestRepository invoiceMatchRequestRepository;
    private final SupplierRepository supplierRepository;
    private final InvoiceRepository invoiceRepository;
    private final SettlementRequestItemRepository settlementRequestItemRepository;
    private final MaterialPurchaseContractRepository materialPurchaseContractRepository;
    private final MaterialPurchaseContractEntryRepository materialPurchaseContractEntryRepository;
    private final InvoiceMatchRequestConverter converter;

    @Transactional(readOnly = true)
    public Page<InvoiceMatchRequestDto> query(InvoiceMatchRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(InvoiceMatchRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(InvoiceMatchRequest.Fields.no).as(String.class), "%" + query.getNo().trim() + "%"))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get(InvoiceMatchRequest.Fields.supplier).get("id"), query.getSupplierId()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(InvoiceMatchRequest.Fields.status), query.getStatus()))
            .getSpec();
        return invoiceMatchRequestRepository.findAll(spec, pageable).map(converter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceMatchRequestDto> getById(Long id) {
        return invoiceMatchRequestRepository.findWithItemsById(id).map(converter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto save(InvoiceMatchRequestDto dto) {
        AssertionUtils.must(dto.getSupplierId() != null, "供应商不能为空");
        var entity = Optional.ofNullable(dto.getId())
            .map(invoiceMatchRequestRepository::require)
            .orElseGet(InvoiceMatchRequest::new);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "非草稿不允许修改");

        entity.setSupplier(supplierRepository.require(dto.getSupplierId()));
        entity.setInvoiceIds(dedupeInvoiceIdsByInvoiceNo(new ArrayList<>(normalizeIdList(dto.getInvoiceIds()))));
        entity.setSettlementItemIds(new ArrayList<>(normalizeIdList(dto.getSettlementItemIds())));

        recomputeTotals(entity);

        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_INVOICE_MATCH_REQUEST));
            entity.setStatus(InvoiceMatchRequestStatus.DRAFT);
        }

        invoiceMatchRequestRepository.save(entity);
        return converter.toDto(invoiceMatchRequestRepository.findWithItemsById(entity.getId()).orElse(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto submit(Long id) {
        var entity = invoiceMatchRequestRepository.require(id);
        AssertionUtils.must(entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "只有草稿可提交");
        entity.setStatus(InvoiceMatchRequestStatus.EFFECTIVE);
        invoiceMatchRequestRepository.save(entity);
        return converter.toDto(invoiceMatchRequestRepository.findWithItemsById(entity.getId()).orElse(entity));
    }

    private static List<Long> normalizeIdList(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }

    /** 相同发票号码只保留一条（按传入顺序保留首次出现的发票 ID；无发票号码时按 ID 区分） */
    private List<Long> dedupeInvoiceIdsByInvoiceNo(List<Long> ids) {
        if (ids.isEmpty()) {
            return ids;
        }
        Map<Long, Invoice> byId = invoiceRepository.findAllById(ids).stream()
            .collect(Collectors.toMap(Invoice::getId, x -> x, (a, b) -> a));
        List<Long> out = new ArrayList<>();
        HashSet<String> seenInvoiceNoKey = new HashSet<>();
        for (Long id : ids) {
            Invoice inv = byId.get(id);
            AssertionUtils.must(inv != null, "发票不存在: " + id);
            String key = StringUtils.isNotBlank(inv.getInvoiceNo()) ? inv.getInvoiceNo().trim() : "__id__" + id;
            if (!seenInvoiceNoKey.add(key)) {
                continue;
            }
            out.add(id);
        }
        return out;
    }

    private void recomputeTotals(InvoiceMatchRequest entity) {
        BigDecimal invTotal = BigDecimal.ZERO;
        for (Long invoiceId : entity.getInvoiceIds()) {
            Invoice inv = invoiceRepository.findById(invoiceId).orElse(null);
            AssertionUtils.must(inv != null, "发票不存在: " + invoiceId);
            invTotal = invTotal.add(Optional.ofNullable(inv.getTotalPrice()).orElse(BigDecimal.ZERO));
        }
        entity.setInvoiceTotalAmount(invTotal);

        Long supplierId = entity.getSupplier().getId();
        BigDecimal settleTotal = BigDecimal.ZERO;
        for (Long settlementItemId : entity.getSettlementItemIds()) {
            settleTotal = settleTotal.add(lineAmountForSettlementItem(settlementItemId, supplierId));
        }
        entity.setReceiptTotalAmount(settleTotal);
    }

    private BigDecimal lineAmountForSettlementItem(Long settlementItemId, Long supplierId) {
        SettlementRequestItem si = settlementRequestItemRepository.findById(settlementItemId).orElse(null);
        AssertionUtils.must(si != null, "结算项不存在: " + settlementItemId);
        AssertionUtils.must(si.getPurchaseItemId() != null, "结算项缺少采购明细: " + settlementItemId);
        var sr = si.getSettlementRequest();
        AssertionUtils.must(sr != null && sr.getPurchaseId() != null, "结算项数据无效: " + settlementItemId);
        MaterialPurchaseContract contract = materialPurchaseContractRepository.findById(sr.getPurchaseId()).orElse(null);
        AssertionUtils.must(contract != null && contract.getSupplier() != null, "采购合同不存在");
        AssertionUtils.must(Objects.equals(contract.getSupplier().getId(), supplierId), "结算项与供应商不匹配");
        var entry = materialPurchaseContractEntryRepository.findById(si.getPurchaseItemId()).orElse(null);
        AssertionUtils.must(entry != null, "采购明细不存在");
        BigDecimal qty = Optional.ofNullable(entry.getPurchaseQuantity()).orElse(BigDecimal.ZERO);
        BigDecimal price = Optional.ofNullable(entry.getUnitPrice()).orElse(BigDecimal.ZERO);
        return qty.multiply(price);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) {
            return;
        }
        var entity = invoiceMatchRequestRepository.findById(id).orElse(null);
        if (entity == null) {
            return;
        }
        AssertionUtils.must(entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "非草稿不允许删除");
        invoiceMatchRequestRepository.delete(entity);
    }
}
