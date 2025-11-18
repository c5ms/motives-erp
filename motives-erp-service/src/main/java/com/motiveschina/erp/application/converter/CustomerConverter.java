package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.CustomerContactDto;
import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.domain.common.partner.Customer;
import com.motiveschina.erp.domain.common.partner.CustomerContact;
import com.motiveschina.erp.domain.common.partner.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
            .customerCode(customer.getCustomerCode())
            .developmentDate(customer.getDevelopmentDate())
            .customerName(customer.getCustomerName())
            .customerNameEn(customer.getCustomerNameEn())
            .shortName(customer.getShortName())
            .regionId(customer.getRegionId())
            .regionName(customer.getRegionName())
            .address(customer.getAddress())
            .addressEn(customer.getAddressEn())
            .phone(customer.getPhone())
            .email(customer.getEmail())
            .establishmentDate(customer.getEstablishmentDate())
            .remark(customer.getRemark())
            .paymentMethod(customer.getPaymentMethod())
            .accountPeriod(customer.getAccountPeriod())
            .paymentTerm(customer.getPaymentTerm())
            .bankName(customer.getBankName())
            .accountNumber(customer.getAccountNumber())
            .swiftCode(customer.getSwiftCode())
            .bankAddress(customer.getBankAddress())
            .isInsured(customer.getIsInsured())
            .insuranceBuyerCode(customer.getInsuranceBuyerCode())
            .insuranceRatio(customer.getInsuranceRatio())
            .insuranceLimit(customer.getInsuranceLimit())
            .status(customer.getStatus())
            .disableTime(customer.getDisableTime())
            .contacts(toContactDtos(customer.getContacts()))
            .build();
    }

    private List<CustomerContactDto> toContactDtos(List<CustomerContact> contacts) {
        if (contacts == null || contacts.isEmpty()) {
            return Collections.emptyList();
        }
        return contacts.stream()
            .map(contact -> CustomerContactDto.builder()
                .id(contact.getId())
                .contactName(contact.getContactName())
                .contactPhone(contact.getContactPhone())
                .contactFax(contact.getContactFax())
                .contactEmail(contact.getContactEmail())
                .build())
            .collect(Collectors.toList());
    }
}


