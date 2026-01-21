package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomerV2Dto;
import com.motiveschina.erp.domain.common.partnerv2.CustomerV2;
import com.motiveschina.erp.domain.common.partnerv2.CustomerV2Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerV2Converter {

    private final CustomerV2Repository customerV2Repository;

    public Optional<CustomerV2Dto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return customerV2Repository.findById(id).map(this::toDto);
    }

    public CustomerV2Dto toDto(CustomerV2 customer) {
        if (customer == null) {
            return null;
        }
        return CustomerV2Dto.builder()
            .id(customer.getId())
            .version(customer.getVersion())
            .code(customer.getCode())
            .name(customer.getName())
            .nameEn(customer.getNameEn())
            .shortName(customer.getShortName())
            .country(customer.getCountry())
            .address(customer.getAddress())
            .addressEn(customer.getAddressEn())
            .phone(customer.getPhone())
            .developmentChannel(customer.getDevelopmentChannel())
            .developmentChannelRemark(customer.getDevelopmentChannelRemark())
            .incoterms(customer.getIncoterms())
            .paymentMethod(customer.getPaymentMethod())
            .settlementCurrency(customer.getSettlementCurrency())
            .bank(customer.getBank())
            .bankAddress(customer.getBankAddress())
            .bankAccount(customer.getBankAccount())
            .swiftCode(customer.getSwiftCode())
            .hasOwnBrand(customer.getHasOwnBrand())
            .ownBrands(customer.getOwnBrands())
            .companyType(customer.getCompanyType())
            .inspectionRequirement(customer.getInspectionRequirement())
            .auditRequirement(customer.getAuditRequirement())
            .auditRequirementDetail(customer.getAuditRequirementDetail())
            .contactName(customer.getContactName())
            .contactPhone(customer.getContactPhone())
            .contactEmail(customer.getContactEmail())
            .isInsured(customer.getIsInsured())
            .insuranceBuyerCode(customer.getInsuranceBuyerCode())
            .insuranceRatio(customer.getInsuranceRatio())
            .insuranceLimit(customer.getInsuranceLimit())
            .remark(customer.getRemark())
            .status(customer.getStatus())
            .build();
    }
}
