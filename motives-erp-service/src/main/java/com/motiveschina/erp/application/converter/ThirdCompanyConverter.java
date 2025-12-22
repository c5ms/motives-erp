package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdCompanyContactDto;
import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.domain.common.partner.ThirdCompany;
import com.motiveschina.erp.domain.common.partner.ThirdCompanyRepository;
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
public class ThirdCompanyConverter {

    private final ThirdCompanyRepository thirdCompanyRepository;

    public Optional<ThirdCompanyDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return thirdCompanyRepository.findById(id).map(this::toDto);
    }

    public ThirdCompanyDto toDto(ThirdCompany thirdCompany) {
        if (thirdCompany == null) {
            return null;
        }
        List<ThirdCompanyContactDto> contacts = null;
        if (CollectionUtils.isNotEmpty(thirdCompany.getContacts())) {
            contacts = thirdCompany.getContacts().stream()
                .map(contact -> ThirdCompanyContactDto.builder()
                    .id(contact.getId())
                    .contactName(contact.getContactName())
                    .contactPhone(contact.getContactPhone())
                    .contactFax(contact.getContactFax())
                    .contactEmail(contact.getContactEmail())
                    .remark(contact.getRemark())
                    .build())
                .collect(Collectors.toList());
        }
        return ThirdCompanyDto.builder()
            .id(thirdCompany.getId())
            .version(thirdCompany.getVersion())
            .name(thirdCompany.getName())
            .nameEn(thirdCompany.getNameEn())
            .shortName(thirdCompany.getShortName())
            .country(thirdCompany.getCountry())
            .region(thirdCompany.getRegion())
            .legalRepresentative(thirdCompany.getLegalRepresentative())
            .unifiedCode(thirdCompany.getUnifiedCode())
            .address(thirdCompany.getAddress())
            .addressEn(thirdCompany.getAddressEn())
            .phone(thirdCompany.getPhone())
            .fax(thirdCompany.getFax())
            .email(thirdCompany.getEmail())
            .bankName(thirdCompany.getBankName())
            .bankAddress(thirdCompany.getBankAddress())
            .swiftCode(thirdCompany.getSwiftCode())
            .bankAccount(thirdCompany.getBankAccount())
            .remark(thirdCompany.getRemark())
            .status(thirdCompany.getStatus())
            .contacts(contacts)
            .build();
    }
}
