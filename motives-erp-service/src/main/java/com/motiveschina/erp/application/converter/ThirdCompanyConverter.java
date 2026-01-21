package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.domain.common.partner.ThirdCompany;
import com.motiveschina.erp.domain.common.partner.ThirdCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
            .contactName(thirdCompany.getContactName())
            .contactPhone(thirdCompany.getContactPhone())
            .contactEmail(thirdCompany.getContactEmail())
            .paymentTerm(thirdCompany.getPaymentTerm())
            .paymentMethod(thirdCompany.getPaymentMethod())
            .settlementCurrency(thirdCompany.getSettlementCurrency())
            .bank(thirdCompany.getBank())
            .bankAddress(thirdCompany.getBankAddress())
            .bankAccount(thirdCompany.getBankAccount())
            .swiftCode(thirdCompany.getSwiftCode())
            .remark(thirdCompany.getRemark())
            .status(thirdCompany.getStatus())
            .build();
    }
}
