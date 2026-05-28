package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.domain.bulk.quotation.BulkQuotation;
import com.motiveschina.erp.domain.sys.user.identity.DingDept;
import com.motiveschina.erp.domain.sys.user.identity.DingDeptRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BulkQuotationConverter {

    private final ModelMapper modelMapper;
    private final DingDeptRepository dingDeptRepository;

    public BulkQuotationDto toDto(BulkQuotation entity) {
        if (entity == null) return null;

        var dto = modelMapper.map(entity, BulkQuotationDto.class);
        dto.setDeptName(getDeptName(entity.getDeptId()));
        return dto;
    }

    private String getDeptName(Long deptId) {
        if (deptId == null) return null;
        return dingDeptRepository.findByDeptId(deptId)
            .map(DingDept::getName)
            .orElse(null);
    }
}
