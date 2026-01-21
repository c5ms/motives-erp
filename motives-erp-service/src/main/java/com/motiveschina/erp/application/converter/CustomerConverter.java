package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerConverter {

    private final CustomerRepository customerRepository;

    public Optional<CustomerDto> toDto(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return customerRepository.findById(id).map(this::toDto);
    }

    public CustomerDto toDto(Customer customer) {
        if (customer == null) {
            return null;
        }
        return CustomerDto.builder()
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

    public Optional<CustomerVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return customerRepository.findById(id).map(this::toVo);
    }

    public CustomerVo toVo(Customer customer) {
        if (customer == null) {
            return null;
        }
        return CustomerVo.builder()
            .id(customer.getId())
            .code(customer.getCode())
            .name(customer.getName())
            .shortName(customer.getShortName())
            .build();
    }
}
