package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.dto.BulkQuotationItemDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationItem;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BulkQuotationConverter {

    private final ModelMapper modelMapper;

    public BulkQuotationDto toDto(BulkQuotation bulkQuotation) {
        if (bulkQuotation == null) {
            return null;
        }
        return modelMapper.map(bulkQuotation, BulkQuotationDto.class);
    }

    public BulkQuotationItemDto toItemDto(BulkQuotationItem item) {
        if (item == null) {
            return null;
        }
        return modelMapper.map(item, BulkQuotationItemDto.class);
    }

}

