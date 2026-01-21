package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierV2Dto;
import com.motiveschina.erp.domain.common.partnerv2.SupplierV2;
import com.motiveschina.erp.domain.common.partnerv2.SupplierV2Repository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierV2Converter {

    private final SupplierV2Repository supplierV2Repository;

    public Optional<SupplierV2Dto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return supplierV2Repository.findById(id).map(this::toDto);
    }

    public SupplierV2Dto toDto(SupplierV2 supplier) {
        if (supplier == null) {
            return null;
        }
        return SupplierV2Dto.builder()
            .id(supplier.getId())
            .version(supplier.getVersion())
            .name(supplier.getName())
            .nameEn(supplier.getNameEn())
            .shortName(supplier.getShortName())
            .developmentChannel(supplier.getDevelopmentChannel())
            .isFabric(supplier.getIsFabric())
            .isAccessory(supplier.getIsAccessory())
            .isBulk(supplier.getIsBulk())
            .isSample(supplier.getIsSample())
            .requiresAdvancePayment(supplier.getRequiresAdvancePayment())
            .nature(supplier.getNature())
            .legalRepresentative(supplier.getLegalRepresentative())
            .phone(supplier.getPhone())
            .contactEmail(supplier.getContactEmail())
            .taxNumber(supplier.getTaxNumber())
            .address(supplier.getAddress())
            .addressEn(supplier.getAddressEn())
            .registerDate(supplier.getRegisterDate())
            .registeredCapital(supplier.getRegisteredCapital())
            .annualSales(supplier.getAnnualSales())
            .employeeNumber(supplier.getEmployeeNumber())
            .contactName(supplier.getContactName())
            .contactPhone(supplier.getContactPhone())
            .contactEmail(supplier.getContactEmail())
            .companyProfile(supplier.getCompanyProfile())
            .majorCustomers(supplier.getMajorCustomers())
            .isGrsCertification(supplier.getIsGrsCertification())
            .paymentMethod(supplier.getPaymentMethod())
            .paymentTerm(supplier.getPaymentTerm())
            .settlementCurrency(supplier.getSettlementCurrency())
            .country(supplier.getCountry())
            .isOversea(supplier.getIsOversea())
            .bank(supplier.getBank())
            .bankAddress(supplier.getBankAddress())
            .bankAccount(supplier.getBankAccount())
            .swiftCode(supplier.getSwiftCode())
            .remark(supplier.getRemark())
            .status(supplier.getStatus())
            .build();
    }
}
