package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsCompanyContactDto;
import com.motiveschina.erp.application.model.dto.LogisticsCompanyDto;
import com.motiveschina.erp.domain.common.partner.LogisticsCompany;
import com.motiveschina.erp.domain.common.partner.LogisticsCompanyRepository;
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
public class LogisticsCompanyConverter {

    private final LogisticsCompanyRepository logisticsCompanyRepository;

    public Optional<LogisticsCompanyDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return logisticsCompanyRepository.findById(id).map(this::toDto);
    }

    public LogisticsCompanyDto toDto(LogisticsCompany logisticsCompany) {
        if (logisticsCompany == null) {
            return null;
        }
        List<LogisticsCompanyContactDto> contacts = null;
        if (CollectionUtils.isNotEmpty(logisticsCompany.getContacts())) {
            contacts = logisticsCompany.getContacts().stream()
                .map(contact -> LogisticsCompanyContactDto.builder()
                    .id(contact.getId())
                    .contactName(contact.getContactName())
                    .contactPhone(contact.getContactPhone())
                    .contactFax(contact.getContactFax())
                    .contactEmail(contact.getContactEmail())
                    .remark(contact.getRemark())
                    .build())
                .collect(Collectors.toList());
        }
        return LogisticsCompanyDto.builder()
            .id(logisticsCompany.getId())
            .version(logisticsCompany.getVersion())
            .name(logisticsCompany.getName())
            .nameEn(logisticsCompany.getNameEn())
            .shortName(logisticsCompany.getShortName())
            .country(logisticsCompany.getCountry())
            .region(logisticsCompany.getRegion())
            .legalRepresentative(logisticsCompany.getLegalRepresentative())
            .registeredCapital(logisticsCompany.getRegisteredCapital())
            .unifiedCode(logisticsCompany.getUnifiedCode())
            .address(logisticsCompany.getAddress())
            .addressEn(logisticsCompany.getAddressEn())
            .phone(logisticsCompany.getPhone())
            .fax(logisticsCompany.getFax())
            .email(logisticsCompany.getEmail())
            .bankName(logisticsCompany.getBankName())
            .bankAddress(logisticsCompany.getBankAddress())
            .swiftCode(logisticsCompany.getSwiftCode())
            .bankAccount(logisticsCompany.getBankAccount())
            .remark(logisticsCompany.getRemark())
            .status(logisticsCompany.getStatus())
            .contacts(contacts)
            .build();
    }
}

