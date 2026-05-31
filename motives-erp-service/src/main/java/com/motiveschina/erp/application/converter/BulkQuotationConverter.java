package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.sys.user.Dept;
import com.motiveschina.erp.domain.sys.user.DeptRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkQuotationConverter {

    private final ModelMapper modelMapper;
    private final DeptRepository deptRepository;

    public BulkQuotationDto toDto(BulkQuotation entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, BulkQuotationDto.class);
        dto.setGroupName(getGroupName(entity.getGroupCode()));
        return dto;
    }

    private String getGroupName(String groupCode) {
        if (groupCode == null) return null;
        return deptRepository.findByDeptCode(groupCode)
            .map(Dept::getName)
            .orElse(null);
    }
}
