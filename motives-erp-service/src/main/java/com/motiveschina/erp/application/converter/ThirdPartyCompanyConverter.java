package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyContactDto;
import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompany;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThirdPartyCompanyConverter {

    private final ThirdPartyCompanyRepository thirdPartyCompanyRepository;

    public Optional<ThirdPartyCompanyDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return thirdPartyCompanyRepository.findById(id).map(this::toDto);
    }

    public ThirdPartyCompanyDto toDto(ThirdPartyCompany thirdPartyCompany) {
        if (thirdPartyCompany == null) {
            return null;
        }
        List<ThirdPartyCompanyContactDto> contacts = null;
        if (CollectionUtils.isNotEmpty(thirdPartyCompany.getContacts())) {
            contacts = thirdPartyCompany.getContacts().stream()
                .map(contact -> ThirdPartyCompanyContactDto.builder()
                    .id(contact.getId())
                    .contactName(contact.getContactName())
                    .contactPhone(contact.getContactPhone())
                    .contactFax(contact.getContactFax())
                    .contactEmail(contact.getContactEmail())
                    .remark(contact.getRemark())
                    .build())
                .collect(Collectors.toList());
        }
        return ThirdPartyCompanyDto.builder()
            .id(thirdPartyCompany.getId())
            .version(thirdPartyCompany.getVersion())
            .name(thirdPartyCompany.getName())
            .nameEn(thirdPartyCompany.getNameEn())
            .shortName(thirdPartyCompany.getShortName())
            .country(thirdPartyCompany.getCountry())
            .region(thirdPartyCompany.getRegion())
            .legalRepresentative(thirdPartyCompany.getLegalRepresentative())
            .unifiedCode(thirdPartyCompany.getUnifiedCode())
            .address(thirdPartyCompany.getAddress())
            .addressEn(thirdPartyCompany.getAddressEn())
            .phone(thirdPartyCompany.getPhone())
            .fax(thirdPartyCompany.getFax())
            .email(thirdPartyCompany.getEmail())
            .bankName(thirdPartyCompany.getBankName())
            .bankAddress(thirdPartyCompany.getBankAddress())
            .swiftCode(thirdPartyCompany.getSwiftCode())
            .bankAccount(thirdPartyCompany.getBankAccount())
            .remark(thirdPartyCompany.getRemark())
            .status(thirdPartyCompany.getStatus())
            .contacts(contacts)
            .build();
    }
}

