package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.QuotationDto;
import com.motiveschina.erp.application.model.dto.QuotationItemDto;
import com.motiveschina.erp.domain.order.Quotation;
import com.motiveschina.erp.domain.order.QuotationItem;
import com.motiveschina.erp.domain.order.QuotationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuotationConverter {

    private final QuotationRepository quotationRepository;

    public Optional<QuotationDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return quotationRepository.findById(id).map(this::toDto);
    }

    public QuotationDto toDto(Quotation quotation) {
        if (quotation == null) {
            return null;
        }
        List<QuotationItemDto> itemDtos = new ArrayList<>();
        if (quotation.getItems() != null) {
            for (QuotationItem item : quotation.getItems()) {
                itemDtos.add(toItemDto(item, quotation.getId()));
            }
        }
        return QuotationDto.builder()
            .id(quotation.getId())
            .version(quotation.getVersion())
            .no(quotation.getNo() != null ? quotation.getNo().toString() : null)
            .customerId(quotation.getCustomer() != null ? quotation.getCustomer().getId() : null)
            .customerName(quotation.getCustomer() != null ? quotation.getCustomer().getName() : null)
            .season(quotation.getSeason())
            .styleNo(quotation.getStyleNo())
            .productName(quotation.getProductName())
            .attachment(quotation.getAttachment())
            .remark(quotation.getRemark())
            .quotationRound(quotation.getQuotationRound())
            .status(quotation.getStatus())
            .items(itemDtos)
            .createAt(quotation.getCreateAt())
            .updateAt(quotation.getUpdateAt())
            .build();
    }

    public QuotationItemDto toItemDto(QuotationItem item) {
        if (item == null) {
            return null;
        }
        return toItemDto(item, item.getQuotation() != null ? item.getQuotation().getId() : null);
    }

    private QuotationItemDto toItemDto(QuotationItem item, Long quotationId) {
        if (item == null) {
            return null;
        }
        return QuotationItemDto.builder()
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

