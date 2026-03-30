package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.InvoiceMatchRequestConverter;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestBatchAllocateCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestInvoiceIdsCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestInvoiceReceiptAllocationCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestItemsCommand;
import com.motiveschina.erp.application.model.dto.InvoiceMatchProgressDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemInvoiceUsageDetailDto;
import com.motiveschina.erp.application.model.query.InvoiceMatchRequestQuery;
import com.motiveschina.erp.application.service.manager.InvoiceManager;
import com.motiveschina.erp.application.service.manager.LedgerManager;
import com.motiveschina.erp.application.service.manager.MaterialPurchaseReceiptManager;
import com.motiveschina.erp.application.service.support.ServiceUtils;
import com.motiveschina.erp.domain.financial.*;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import com.motiveschina.erp.domain.shared.constants.DomainConstants;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.BusinessException;
import com.motiveschina.erp.framework.core.NotFoundException;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceMatchRequestService {

    private final InvoiceMatchRequestRepository invoiceMatchRequestRepository;
    private final SupplierRepository supplierRepository;
    private final InvoiceRepository invoiceRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final MaterialPurchaseReceiptManager materialPurchaseReceiptManager;
    private final InvoiceManager invoiceManager;
    private final LedgerManager ledgerManager;
    private final InvoiceMatchRequestConverter invoiceMatchRequestConverter;

    @Transactional(readOnly = true)
    public Page<InvoiceMatchRequestDto> query(InvoiceMatchRequestQuery query, Pageable pageable) {
        var spec = Specifications.query(InvoiceMatchRequest.class)
            .and(StringUtils.isNotBlank(query.getNo()), (root, q, b) -> b.like(root.get(InvoiceMatchRequest.Fields.no).as(String.class), "%" + query.getNo().trim() + "%"))
            .and(query.getSupplierId() != null, (root, q, b) -> b.equal(root.get(InvoiceMatchRequest.Fields.supplier).get("id"), query.getSupplierId()))
            .and(query.getStatus() != null, (root, q, b) -> b.equal(root.get(InvoiceMatchRequest.Fields.status), query.getStatus()))
            .getSpec();
        return invoiceMatchRequestRepository.findAll(spec, pageable).map(invoiceMatchRequestConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceMatchRequestDto> getById(Long id) {
        return invoiceMatchRequestRepository.findById(id).map(invoiceMatchRequestConverter::toEnrichedDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto save(InvoiceMatchRequestDto dto) {
        AssertionUtils.must(dto.getSupplierId() != null, "供应商不能为空");
        var entity = Optional.ofNullable(dto.getId())
            .map(id -> invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty))
            .orElseGet(InvoiceMatchRequest::new);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        entity.setSupplier(supplierRepository.require(dto.getSupplierId()));
        if (entity.isNew()) {
            entity.setNo(ServiceUtils.nextNo(DomainConstants.BIZ_INVOICE_MATCH_REQUEST));
            entity.setStatus(InvoiceMatchRequestStatus.DRAFT);
        }
        invoiceMatchRequestRepository.save(entity);
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto saveInvoices(Long id, InvoiceMatchRequestInvoiceIdsCommand cmd) {
        if (cmd == null) {
            cmd = new InvoiceMatchRequestInvoiceIdsCommand();
        }
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var existingIds = entity.getInvoiceIds() != null ? new ArrayList<>(entity.getInvoiceIds()) : new ArrayList<Long>();
        var newIds = Optional.ofNullable(cmd.getInvoiceIds()).orElse(List.of());
        existingIds.addAll(newIds);
        entity.setInvoiceIds(existingIds.stream().filter(Objects::nonNull).distinct().toList());
        this.calculateInvoiceAmount(entity);
        invoiceMatchRequestRepository.save(entity);
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto removeInvoice(Long id, Long invoiceId) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var currentIds = entity.getInvoiceIds() != null ? new ArrayList<>(entity.getInvoiceIds()) : new ArrayList<Long>();
        var removed = currentIds.removeIf(i -> Objects.equals(i, invoiceId));
        if (removed) {
            entity.setInvoiceIds(currentIds.stream().filter(Objects::nonNull).distinct().toList());
            this.calculateInvoiceAmount(entity);
            invoiceMatchRequestRepository.save(entity);
        }
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto saveReceiptItems(Long id, InvoiceMatchRequestItemsCommand cmd) {
        if (cmd == null) {
            cmd = new InvoiceMatchRequestItemsCommand();
        }
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var itemDtos = Optional.ofNullable(cmd.getItems()).orElse(List.of());

        var existingReceiptItemIds = entity.getItems().stream()
            .map(InvoiceMatchRequestItem::getMaterialPurchaseReceiptItemId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());

        var newReceiptItemIds = itemDtos.stream()
            .map(InvoiceMatchRequestItemDto::getMaterialPurchaseReceiptItemId)
            .filter(Objects::nonNull)
            .filter(x -> !existingReceiptItemIds.contains(x))
            .distinct()
            .toList();

        var items = entity.getItems();
        for (var receiptItemId : newReceiptItemIds) {
            var dto = itemDtos.stream()
                .filter(x -> Objects.equals(receiptItemId, x.getMaterialPurchaseReceiptItemId()))
                .findFirst().orElse(null);
            if (dto == null) continue;

            InvoiceMatchRequestItem invoiceMatchRequestItem = new InvoiceMatchRequestItem();
            invoiceMatchRequestItem.setRequest(entity);
            invoiceMatchRequestItem.setMaterialPurchaseReceiptItemId(dto.getMaterialPurchaseReceiptItemId());
            invoiceMatchRequestItem.setMaterialPurchaseReceiptId(dto.getMaterialPurchaseReceiptId());
            invoiceMatchRequestItem.setMaterialPurchaseSettlementId(dto.getMaterialPurchaseSettlementId());
            items.add(invoiceMatchRequestItem);
        }

        var allReceiptItemIds = items.stream()
            .map(InvoiceMatchRequestItem::getMaterialPurchaseReceiptItemId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        var receiptItemsForSettlement = materialPurchaseReceiptItemRepository.findAllById(allReceiptItemIds);
        entity.setSettlementTotalAmount(MaterialPurchaseReceiptItem.sumSettlementAmount(receiptItemsForSettlement));
        invoiceMatchRequestRepository.save(entity);
        return invoiceMatchRequestConverter.toEnrichedDto(entity);

    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto removeReceiptItem(Long id, Long materialPurchaseReceiptItemId) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var affectedInvoiceIds = extractInvoiceIdsByReceiptItemId(entity, materialPurchaseReceiptItemId);
        entity.getItems().removeIf(it -> Objects.equals(materialPurchaseReceiptItemId, it.getMaterialPurchaseReceiptItemId()));
        entity.summaryMatchedInvoiceAmount();
        invoiceMatchRequestRepository.save(entity);
        invoiceManager.refreshSurplusAmountByInvoiceIds(affectedInvoiceIds);
        //todo 需要更新收料信息,和发票上的余量  (如果匹配了发票)
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto saveInvoiceReceiptAllocation(Long id, InvoiceMatchRequestInvoiceReceiptAllocationCommand cmd) {
        AssertionUtils.must(cmd != null && cmd.getMaterialPurchaseReceiptItemId() != null, "收料条目不能为空");
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var item = entity.getItems().stream()
            .filter(x -> Objects.equals(cmd.getMaterialPurchaseReceiptItemId(), x.getMaterialPurchaseReceiptItemId()))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("收料匹配行不存在"));
        var affectedInvoiceIds = extractInvoiceIdsFromItem(item);
        invoiceMatch(item, cmd.getInvoiceDetails());
        entity.summaryMatchedInvoiceAmount();
        invoiceMatchRequestRepository.save(entity);
        invoiceManager.refreshSurplusAmountByInvoiceIds(affectedInvoiceIds);
        materialPurchaseReceiptManager.calculateReceiptInvoicedAmount(item);
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto clearInvoiceReceiptAllocation(Long id, Long materialPurchaseReceiptItemId) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == null || entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");
        var item = entity.getItems().stream()
            .filter(x -> Objects.equals(materialPurchaseReceiptItemId, x.getMaterialPurchaseReceiptItemId()))
            .findFirst()
            .orElseThrow(() -> BusinessException.of("收料匹配行不存在"));
        var affectedInvoiceIds = extractInvoiceIdsFromItem(item);
        item.getInvoiceDetails().clear();
        entity.summaryMatchedInvoiceAmount();
        invoiceMatchRequestRepository.save(entity);
        invoiceManager.refreshSurplusAmountByInvoiceIds(affectedInvoiceIds);
        materialPurchaseReceiptManager.calculateReceiptInvoicedAmount(item);
        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto batchAllocate(Long id, InvoiceMatchRequestBatchAllocateCommand cmd) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许修改");

        var allocations = Optional.ofNullable(cmd.getAllocations()).orElse(List.of());
        AssertionUtils.must(!allocations.isEmpty(), "分配明细不能为空");

        var invoiceIds = Optional.ofNullable(entity.getInvoiceIds()).orElse(List.of());
        var byReceiptItem = allocations.stream()
            .filter(a -> a.getMaterialPurchaseReceiptItemId() != null)
            .collect(Collectors.groupingBy(InvoiceMatchRequestBatchAllocateCommand.AllocationItem::getMaterialPurchaseReceiptItemId));

        var affectedInvoiceIds = new HashSet<Long>();

        for (var entry : byReceiptItem.entrySet()) {
            var item = entity.getItems().stream()
                .filter(x -> Objects.equals(entry.getKey(), x.getMaterialPurchaseReceiptItemId()))
                .findFirst()
                .orElseThrow(() -> BusinessException.of("收料匹配行不存在: " + entry.getKey()));

            var details = entry.getValue().stream()
                .map(a -> {
                    AssertionUtils.must(invoiceIds.contains(a.getInvoiceId()), "发票不在本登记单中: " + a.getInvoiceId());
                    affectedInvoiceIds.add(a.getInvoiceId());

                    var d = new InvoiceUsageDetail();
                    d.setMatchItem(item);
                    d.setInvoiceId(a.getInvoiceId());
                    d.setUsedAmountWithTax(a.getUsedAmountWithTax());
                    return d;
                })
                .toList();

            item.getInvoiceDetails().clear();
            item.getInvoiceDetails().addAll(details);
        }

        entity.summaryMatchedInvoiceAmount();
        invoiceMatchRequestRepository.save(entity);
        invoiceManager.refreshSurplusAmountByInvoiceIds(new ArrayList<>(affectedInvoiceIds));

        for (var receiptItemId : byReceiptItem.keySet()) {
            var item = entity.getItems().stream()
                .filter(x -> Objects.equals(receiptItemId, x.getMaterialPurchaseReceiptItemId()))
                .findFirst().orElse(null);
            if (item != null) {
                materialPurchaseReceiptManager.calculateReceiptInvoicedAmount(item);
            }
        }

        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(readOnly = true)
    public InvoiceMatchProgressDto getMatchProgress(Long id) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);

        var dto = new InvoiceMatchProgressDto();
        dto.setInvoiceTotalAmount(cn.hutool.core.util.NumberUtil.nullToZero(entity.getInvoiceTotalAmount()));
        dto.setSettlementTotalAmount(cn.hutool.core.util.NumberUtil.nullToZero(entity.getSettlementTotalAmount()));
        dto.setMatchedInvoiceTotalAmount(cn.hutool.core.util.NumberUtil.nullToZero(entity.getMatchedInvoiceTotalAmount()));

        dto.setUnmatchedAmount(dto.getSettlementTotalAmount().subtract(dto.getMatchedInvoiceTotalAmount()));
        dto.setInvoiceSurplusAmount(dto.getInvoiceTotalAmount().subtract(dto.getMatchedInvoiceTotalAmount()));

        if (dto.getSettlementTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            dto.setProgressPercent(cn.hutool.core.util.NumberUtil.div(
                dto.getMatchedInvoiceTotalAmount(),
                dto.getSettlementTotalAmount(),
                4
            ).multiply(BigDecimal.valueOf(100)));
        } else {
            dto.setProgressPercent(BigDecimal.ZERO);
        }

        var cmp = dto.getMatchedInvoiceTotalAmount().compareTo(dto.getSettlementTotalAmount());
        if (cmp == 0) {
            dto.setStatus(InvoiceMatchStatus.BALANCED);
        } else if (cmp > 0) {
            dto.setStatus(InvoiceMatchStatus.SURPLUS);
        } else {
            dto.setStatus(InvoiceMatchStatus.DEFICIT);
        }

        return dto;
    }

    private void calculateInvoiceAmount(InvoiceMatchRequest entity) {
        var ids = entity.getInvoiceIds() == null ? List.<Long>of() : entity.getInvoiceIds();
        var invoices = invoiceRepository.findAllById(ids);
        entity.setInvoiceTotalAmount(invoices.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        invoiceMatchRequestRepository.save(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto submit(Long id) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(
            entity.getStatus() == InvoiceMatchRequestStatus.DRAFT
                || entity.getStatus() == InvoiceMatchRequestStatus.CANCELLED,
            "只有草稿或已撤销可提交"
        );
        entity.setStatus(InvoiceMatchRequestStatus.EFFECTIVE);
        invoiceMatchRequestRepository.save(entity);

        syncInvoiceInfoToLedger(entity);

        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public InvoiceMatchRequestDto revoke(Long id) {
        var entity = invoiceMatchRequestRepository.findById(id).orElseThrow(NotFoundException::empty);
        AssertionUtils.must(entity.getStatus() == InvoiceMatchRequestStatus.EFFECTIVE, "只有生效可撤销");
        entity.setStatus(InvoiceMatchRequestStatus.CANCELLED);
        invoiceMatchRequestRepository.save(entity);

        if (entity.getItems() != null) {
            for (var item : entity.getItems()) {
                if (item.getMaterialPurchaseReceiptItemId() != null) {
                    ledgerManager.clearInvoiceInfo(item.getMaterialPurchaseReceiptItemId());
                }
            }
        }

        return invoiceMatchRequestConverter.toEnrichedDto(entity);
    }

    private void syncInvoiceInfoToLedger(InvoiceMatchRequest entity) {
        if (entity.getItems() == null) return;

        var byReceiptItemId = entity.getItems().stream()
            .filter(item -> item.getMaterialPurchaseReceiptItemId() != null)
            .collect(Collectors.groupingBy(InvoiceMatchRequestItem::getMaterialPurchaseReceiptItemId));

        for (var entry : byReceiptItemId.entrySet()) {
            var items = entry.getValue();

            var invoiceIds = items.stream()
                .filter(item -> item.getInvoiceDetails() != null)
                .flatMap(item -> item.getInvoiceDetails().stream())
                .map(InvoiceUsageDetail::getInvoiceId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

            var invoicedAmount = items.stream()
                .filter(item -> item.getInvoiceDetails() != null)
                .flatMap(item -> item.getInvoiceDetails().stream())
                .map(InvoiceUsageDetail::getUsedAmountWithTax)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            ledgerManager.syncInvoiceInfoFromMatch(entry.getKey(), invoiceIds, invoicedAmount);
        }
    }


    private static void invoiceMatch(
        InvoiceMatchRequestItem owner,
        List<InvoiceMatchRequestItemInvoiceUsageDetailDto> raws) {
        owner.getInvoiceDetails().clear();
        if (raws == null || raws.isEmpty()) {
            return;
        }
        for (var x : raws) {
            var d = new InvoiceUsageDetail();
            d.setMatchItem(owner);
            d.setInvoiceId(x.getInvoiceId());
            d.setUsedAmountWithTax(x.getUsedAmountWithTax());
            owner.getInvoiceDetails().add(d);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (id == null) return;
        var entity = invoiceMatchRequestRepository.findById(id).orElse(null);
        if (entity == null) return;
        AssertionUtils.must(entity.getStatus() == InvoiceMatchRequestStatus.DRAFT, "已提交数据不允许删除");
        var affectedInvoiceIds = extractInvoiceIds(entity);
        invoiceMatchRequestRepository.delete(entity);
        invoiceManager.refreshSurplusAmountByInvoiceIds(affectedInvoiceIds);
    }

    private static List<Long> extractInvoiceIdsByReceiptItemId(InvoiceMatchRequest request, Long materialPurchaseReceiptItemId) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            return List.of();
        }
        return request.getItems().stream()
            .filter(Objects::nonNull)
            .filter(x -> Objects.equals(materialPurchaseReceiptItemId, x.getMaterialPurchaseReceiptItemId()))
            .filter(x -> x.getInvoiceDetails() != null)
            .flatMap(x -> x.getInvoiceDetails().stream())
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    }

    private static List<Long> extractInvoiceIds(InvoiceMatchRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            return List.of();
        }
        return request.getItems().stream()
            .filter(Objects::nonNull)
            .filter(x -> x.getInvoiceDetails() != null)
            .flatMap(x -> x.getInvoiceDetails().stream())
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    }

    private static List<Long> extractInvoiceIdsFromItem(InvoiceMatchRequestItem item) {
        if (item == null || item.getInvoiceDetails() == null || item.getInvoiceDetails().isEmpty()) {
            return List.of();
        }
        return item.getInvoiceDetails().stream()
            .map(InvoiceUsageDetail::getInvoiceId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
    }
}
