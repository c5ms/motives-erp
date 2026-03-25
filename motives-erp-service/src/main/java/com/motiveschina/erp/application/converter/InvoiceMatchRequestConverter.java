package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestItemDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequest;
import com.motiveschina.erp.domain.financial.InvoiceMatchRequestItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class InvoiceMatchRequestConverter {

    private final ModelMapper modelMapper;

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
        dto.setReceiptTotalAmount(entity.getReceiptTotalAmount());
        dto.setInvoiceTotalAmount(entity.getInvoiceTotalAmount());
        dto.setInvoiceIds(entity.getInvoiceIds() != null ? List.copyOf(entity.getInvoiceIds()) : List.of());
        dto.setSettlementItemIds(entity.getSettlementItemIds() != null ? List.copyOf(entity.getSettlementItemIds()) : List.of());
        dto.setStatus(entity.getStatus());
        if (entity.getItems() != null) {
            dto.setItems(entity.getItems().stream()
                .sorted(Comparator.comparing(InvoiceMatchRequestItem::getId, Comparator.nullsLast(Long::compareTo)))
                .map(this::itemToDto)
                .collect(Collectors.toList()));
        }
        return dto;
    }

    private InvoiceMatchRequestItemDto itemToDto(InvoiceMatchRequestItem item) {
        var d = new InvoiceMatchRequestItemDto();
        d.setId(item.getId());
        d.setVersion(item.getVersion());
        d.setCreateAt(item.getCreateAt());
        d.setUpdateAt(item.getUpdateAt());
        d.setSettlementItemId(item.getSettlementItemId());
        d.setInvoiceId(item.getInvoiceId());
        d.setMatchPrice(item.getMatchPrice());
        d.setMatchQty(item.getMatchQty());
        d.setMatchAmount(item.getMatchAmount());
        d.setDeductionType(item.getDeductionType());
        d.setDeductionRemark(item.getDeductionRemark());
        d.setDeductionAmount(item.getDeductionAmount());
        return d;
    }
}
