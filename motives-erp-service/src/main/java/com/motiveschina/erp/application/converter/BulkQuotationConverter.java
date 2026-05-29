package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.sys.group.SystemGroup;
import com.motiveschina.erp.domain.sys.group.SystemGroupRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkQuotationConverter {

    private final ModelMapper modelMapper;
    private final SystemGroupRepository systemGroupRepository;

    public BulkQuotationDto toDto(BulkQuotation entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, BulkQuotationDto.class);
        dto.setDeptName(getSystemGroupName(entity.getDeptCode()));
        return dto;
    }

    private String getSystemGroupName(String deptCode) {
        if (deptCode == null) return null;
        return systemGroupRepository.findByCode(deptCode)
            .map(SystemGroup::getName)
            .orElse(null);
    }
}
