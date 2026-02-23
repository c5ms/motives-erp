package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor

public class BulkQuotationConverter {

    private final ModelMapper modelMapper;

    public BulkQuotationDto toDto(BulkQuotation entity) {
        return entity == null ? null : modelMapper.map(entity, BulkQuotationDto.class);
    }
}
