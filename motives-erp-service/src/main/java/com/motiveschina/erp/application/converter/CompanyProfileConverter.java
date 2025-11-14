package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CompanyProfileDto;
import com.motiveschina.erp.application.model.vo.CompanyProfileVo;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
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
public class CompanyProfileConverter {

    private final CompanyProfileRepository companyProfileRepository;
    private final ModelMapper modelMapper;

    public Optional<CompanyProfileDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return companyProfileRepository.findById(id).map(this::toDto);
    }

    public CompanyProfileDto toDto(CompanyProfile companyProfile) {
        if (companyProfile == null) {
            return null;
        }
        return CompanyProfileDto.builder()
            .id(companyProfile.getId())
            .version(companyProfile.getVersion())
            .nameCn(companyProfile.getNameCn())
            .nameEn(companyProfile.getNameEn())
            .unifiedCode(companyProfile.getUnifiedCode())
            .addressCn(companyProfile.getAddressCn())
            .addressEn(companyProfile.getAddressEn())
            .signingLocation(companyProfile.getSigningLocation())
            .phone(companyProfile.getPhone())
            .fax(companyProfile.getFax())
            .contactPerson(companyProfile.getContactPerson())
            .website(companyProfile.getWebsite())
            .email(companyProfile.getEmail())
            .bankName(companyProfile.getBankName())
            .bankAddress(companyProfile.getBankAddress())
            .swiftCode(companyProfile.getSwiftCode())
            .bankAccount(companyProfile.getBankAccount())
            .isDefault(companyProfile.getIsDefault())
            .build();
    }

    public Optional<CompanyProfileVo> toVo(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return companyProfileRepository.findById(id).map((element) -> modelMapper.map(element, CompanyProfileVo.class));
    }
}

