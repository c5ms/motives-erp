package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItem;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkQuotationConverter {

    private final BulkQuotationRepository bulkQuotationRepository;

    public Optional<BulkQuotationDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return bulkQuotationRepository.findById(id).map(this::toDto);
    }

    public BulkQuotationDto toDto(BulkQuotation bulkQuotation) {
        if (bulkQuotation == null) {
            return null;
        }
        List<BulkQuotationItemDto> itemDtos = new ArrayList<>();
        if (bulkQuotation.getItems() != null) {
            for (BulkQuotationItem item : bulkQuotation.getItems()) {
                itemDtos.add(toItemDto(item, bulkQuotation.getId()));
            }
        }
        return BulkQuotationDto.builder()
            .id(bulkQuotation.getId())
            .version(bulkQuotation.getVersion())
            .no(bulkQuotation.getNo() != null ? bulkQuotation.getNo().toString() : null)
            .customerId(bulkQuotation.getCustomer() != null ? bulkQuotation.getCustomer().getId() : null)
            .customerName(bulkQuotation.getCustomer() != null ? bulkQuotation.getCustomer().getShortName() : null)
            .season(bulkQuotation.getSeason())
            .styleNo(bulkQuotation.getStyleNo())
            .productName(bulkQuotation.getProductName())
            .attachment(bulkQuotation.getAttachment())
            .remark(bulkQuotation.getRemark())
            .quotationRound(bulkQuotation.getQuotationRound())
            .status(bulkQuotation.getStatus())
            .items(itemDtos)
            .createAt(bulkQuotation.getCreateAt())
            .updateAt(bulkQuotation.getUpdateAt())
            .build();
    }

    public BulkQuotationItemDto toItemDto(BulkQuotationItem item) {
        if (item == null) {
            return null;
        }
        return toItemDto(item, item.getBulkQuotation() != null ? item.getBulkQuotation().getId() : null);
    }

    private BulkQuotationItemDto toItemDto(BulkQuotationItem item, Long quotationId) {
        if (item == null) {
            return null;
        }
        return BulkQuotationItemDto.builder()
            .id(item.getId())
            .version(item.getVersion())
            .no(item.getNo())
            .color(item.getColor())
            .quotationId(quotationId)
            .qty(item.getQty())
            .unitCost(item.getUnitCost())
            .unitPrice(item.getUnitPrice())
            .gp(item.getGp())
            .currency(item.getCurrency())
            .isReturn(item.getIsReturn())
            .incoterms(item.getIncoterms())
            .remark(item.getRemark())
            .build();
    }
}

