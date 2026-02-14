package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SupplierConverter {

    private final SupplierRepository supplierRepository;

    public Optional<SupplierDto> toDto(Long id) {
        if (null == id) {
            return Optional.empty();
        }
        return supplierRepository.findById(id).map(this::toDto);
    }

    public SupplierDto toDto(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return SupplierDto.builder()
            .id(supplier.getId())
            .version(supplier.getVersion())
            .name(supplier.getName())
            .code(supplier.getCode())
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

    public Optional<SupplierVo> toVo(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return supplierRepository.findById(id).map(this::toVo);
    }

    public SupplierVo toVo(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return SupplierVo.builder()
            .id(supplier.getId())
            .name(supplier.getName())
            .code(supplier.getCode())
            .shortName(supplier.getShortName())
            .build();
    }
}
