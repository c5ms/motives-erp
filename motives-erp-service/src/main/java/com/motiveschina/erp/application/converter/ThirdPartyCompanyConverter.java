package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.application.model.vo.ThirdPartyCompanyVo;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompany;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThirdPartyCompanyConverter {

    private final ThirdPartyCompanyRepository thirdPartyCompanyRepository;
    private final ModelMapper modelMapper;

    public Optional<ThirdPartyCompanyDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return thirdPartyCompanyRepository.findById(id).map(this::toDto);
    }

    public ThirdPartyCompanyDto toDto(ThirdPartyCompany thirdPartyCompany) {
        if (thirdPartyCompany == null) {
            return null;
        }
        return ThirdPartyCompanyDto.builder()
            .id(thirdPartyCompany.getId())
            .version(thirdPartyCompany.getVersion())
            .fullName(thirdPartyCompany.getFullName())
            .fullNameEn(thirdPartyCompany.getFullNameEn())
            .shortName(thirdPartyCompany.getShortName())
            .country(thirdPartyCompany.getCountry())
            .region(thirdPartyCompany.getRegion())
            .legalRepresentative(thirdPartyCompany.getLegalRepresentative())
            .unifiedCode(thirdPartyCompany.getUnifiedCode())
            .address(thirdPartyCompany.getAddress())
            .addressEn(thirdPartyCompany.getAddressEn())
            .phone(thirdPartyCompany.getPhone())
            .fax(thirdPartyCompany.getFax())
            .contactPerson(thirdPartyCompany.getContactPerson())
            .email(thirdPartyCompany.getEmail())
            .bankName(thirdPartyCompany.getBankName())
            .bankAddress(thirdPartyCompany.getBankAddress())
            .swiftCode(thirdPartyCompany.getSwiftCode())
            .bankAccount(thirdPartyCompany.getBankAccount())
            .remarks(thirdPartyCompany.getRemarks())
            .isDisabled(thirdPartyCompany.getIsDisabled())
            .build();
    }

    public Optional<ThirdPartyCompanyVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return thirdPartyCompanyRepository.findById(id).map(element -> modelMapper.map(element, ThirdPartyCompanyVo.class));
    }
}


