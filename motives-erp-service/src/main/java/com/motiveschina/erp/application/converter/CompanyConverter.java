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
        return modelMapper.map(company, CompanyDto.class);
    }

    public CompanyVo toVo(Company company) {
        if (company == null) return null;
        return modelMapper.map(company, CompanyVo.class);
    }
}
