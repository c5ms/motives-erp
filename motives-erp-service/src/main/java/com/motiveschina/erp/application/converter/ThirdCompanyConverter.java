package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThirdCompanyConverter {

    private final ThirdCompanyRepository thirdCompanyRepository;
    private final ModelMapper modelMapper;

    public ThirdCompanyDto toDto(ThirdCompany thirdCompany) {
        if (thirdCompany == null) {
            return null;
        }
        return modelMapper.map(thirdCompany, ThirdCompanyDto.class);
    }
}
