package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.LogisticsCompanyDto;
import com.motiveschina.erp.domain.common.partner.LogisticsCompany;
import com.motiveschina.erp.domain.common.partner.LogisticsCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
            .contactName(logisticsCompany.getContactName())
            .contactPhone(logisticsCompany.getContactPhone())
            .contactEmail(logisticsCompany.getContactEmail())
            .paymentTerm(logisticsCompany.getPaymentTerm())
            .paymentMethod(logisticsCompany.getPaymentMethod())
            .settlementCurrency(logisticsCompany.getSettlementCurrency())
            .bank(logisticsCompany.getBank())
            .bankAddress(logisticsCompany.getBankAddress())
            .bankAccount(logisticsCompany.getBankAccount())
            .swiftCode(logisticsCompany.getSwiftCode())
            .remark(logisticsCompany.getRemark())
            .status(logisticsCompany.getStatus())
            .build();
    }
}
