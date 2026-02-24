package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ThirdCompanyConverter {

    private final ModelMapper modelMapper;

    public ThirdCompanyDto toDto(ThirdCompany thirdCompany) {
        if (thirdCompany == null) {
            return null;
        }
        return modelMapper.map(thirdCompany, ThirdCompanyDto.class);
    }
}
