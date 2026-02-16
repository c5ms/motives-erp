package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.vo.CompanyVo;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyConverter {

    private final CompanyRepository companyRepository;
    private final ModelMapper modelMapper;

    public CompanyDto toDto(Company company) {
        if (company == null) return null;
        return modelMapper.map(company, CompanyDto.class);
    }

    public Optional<CompanyVo> toVo(Long id) {
        if (id == null) return Optional.empty();
        return companyRepository.findById(id).map(e -> modelMapper.map(e, CompanyVo.class));
    }
}
