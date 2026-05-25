package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.sys.company.Company;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompanyConverter {

    private final ModelMapper modelMapper;

    public CompanyDto toDto(Company company) {
        if (company == null) return null;
        var dto = modelMapper.map(company, CompanyDto.class);
        dto.setIsTariffBearer(company.isTariffBearer());
        dto.setIsCommissionBearer(company.isCommissionBearer());
        return dto;
    }

    public CompanyVo toVo(Company company) {
        if (company == null) return null;
        return modelMapper.map(company, CompanyVo.class);
    }
}
