package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemInvoiceUsageDetailDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.Invoice;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequest;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import com.motiveschina.erp.domain.financial.InvoiceRepository;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItem;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReceiptItemRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceMatchRequestConverter {

    private final ModelMapper modelMapper;
    private final InvoiceRepository invoiceRepository;
    private final MaterialPurchaseReceiptItemRepository materialPurchaseReceiptItemRepository;
    private final InvoiceConverter invoiceConverter;
    private final MaterialPurchaseReceiptItemConverter materialPurchaseReceiptItemConverter;

    public InvoiceMatchRequestDto toDto(InvoiceMatchRequest entity) {
        if (entity == null) {
            return null;
        }
        var dto = new InvoiceMatchRequestDto();
        dto.setId(entity.getId());
        dto.setVersion(entity.getVersion());
        dto.setCreateAt(entity.getCreateAt());
        dto.setUpdateAt(entity.getUpdateAt());
        dto.setNo(entity.getNo() != null ? entity.getNo().toString() : null);
        dto.setSupplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null);
        dto.setSupplier(entity.getSupplier() != null ? modelMapper.map(entity.getSupplier(), SupplierVo.class) : null);
        dto.setSettlementTotalAmount(entity.getSettlementTotalAmount());
        dto.setInvoiceTotalAmount(entity.getInvoiceTotalAmount());
        dto.setMatchedInvoiceTotalAmount(entity.getMatchedInvoiceTotalAmount());
        dto.setInvoiceIds(entity.getInvoiceIds() != null ? List.copyOf(entity.getInvoiceIds()) : List.of());
        dto.setStatus(entity.getStatus());
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                .sorted(Comparator.comparing(InvoiceMatchRequestItem::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::itemToDto)
                .collect(Collectors.toList()));
        }
        return dto;
    }

    public InvoiceMatchRequestDto toEnrichedDto(InvoiceMatchRequest entity) {
        var dto = toDto(entity);
        if (dto == null) {
            return null;
        }
        dto.setInvoices(loadInvoices(dto.getInvoiceIds()));
        dto.setPickReceiptItemRows(loadPickReceiptItemRows(dto.getItems()));
        return dto;
    }

    private List<InvoiceDto> loadInvoices(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        var norm = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (norm.isEmpty()) {
            return List.of();
        }
        var byId = invoiceRepository.findAllById(norm).stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(Invoice::getId, x -> x, (a, b) -> a));
        List<InvoiceDto> out = new ArrayList<>();
        for (Long id : norm) {
            var inv = byId.get(id);
            if (inv == null) {
                continue;
            }
            var d = invoiceConverter.toDto(inv);
            d.setItems(List.of());
            out.add(d);
        }
        return out;
    }

    private List<MaterialPurchaseSettlementPickReceiptItemDto> loadPickReceiptItemRows(List<InvoiceMatchRequestItemDto> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        var receiptItemIds = items.stream()
            .map(InvoiceMatchRequestItemDto::getMaterialPurchaseReceiptItemId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (receiptItemIds.isEmpty()) {
            return List.of();
        }
        var loaded = materialPurchaseReceiptItemRepository.findAllByIdInWithSettlementAndReceipt(receiptItemIds);
        Map<Long, MaterialPurchaseReceiptItem> byId = loaded.stream()
            .filter(x -> x.getId() != null)
            .collect(Collectors.toMap(MaterialPurchaseReceiptItem::getId, x -> x, (a, b) -> a));

        List<MaterialPurchaseSettlementPickReceiptItemDto> out = new ArrayList<>();
        for (Long id : receiptItemIds) {
            var it = byId.get(id);
            if (it == null) {
                continue;
            }
            var row = new MaterialPurchaseSettlementPickReceiptItemDto();
            row.setReceiptItemId(it.getId());
            if (it.getSettlement() != null) {
                row.setSettlementId(it.getSettlement().getId());
                row.setSettlementNo(it.getSettlement().getNo() != null ? it.getSettlement().getNo().toString() : null);
            }
            if (it.getReceipt() != null) {
                row.setReceiptId(it.getReceipt().getId());
                row.setReceiptNo(it.getReceipt().getNo() != null ? it.getReceipt().getNo().toString() : null);
                if (it.getReceipt().getContract() != null && it.getReceipt().getContract().getNo() != null) {
                    row.setContractNo(it.getReceipt().getContract().getNo().toString());
                }
            }
            row.setItem(materialPurchaseReceiptItemConverter.toDto(it));
            out.add(row);
        }
        return out;
    }

    private InvoiceMatchRequestItemDto itemToDto(InvoiceMatchRequestItem item) {
        var d = new InvoiceMatchRequestItemDto();
        d.setId(item.getId());
        d.setVersion(item.getVersion());
        d.setCreateAt(item.getCreateAt());
        d.setUpdateAt(item.getUpdateAt());
        d.setMaterialPurchaseReceiptItemId(item.getMaterialPurchaseReceiptItemId());
        d.setMaterialPurchaseReceiptId(item.getMaterialPurchaseReceiptId());
        d.setMaterialPurchaseSettlementId(item.getMaterialPurchaseSettlementId());
        d.setInvoiceDetails(item.getInvoiceDetails() != null
            ? item.getInvoiceDetails().stream().map(this::allocationToDto).collect(Collectors.toList())
            : List.of());
        return d;
    }

    private InvoiceMatchRequestItemInvoiceUsageDetailDto allocationToDto(com.motiveschina.erp.domain.financial.InvoiceUsageDetail a) {
        var d = new InvoiceMatchRequestItemInvoiceUsageDetailDto();
        if (a == null) {
            return d;
        }
        d.setInvoiceId(a.getInvoiceId());
        d.setUsedAmountWithTax(a.getUsedAmountWithTax());
        return d;
    }
}
