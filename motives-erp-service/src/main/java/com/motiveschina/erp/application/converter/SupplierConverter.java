package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierContactDto;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierContact;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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
        List<SupplierContactDto> contactDtos = new ArrayList<>();
        if (supplier.getContacts() != null) {
            for (SupplierContact contact : supplier.getContacts()) {
                contactDtos.add(SupplierContactDto.builder()
                    .id(contact.getId())
                    .contactName(contact.getContactName())
                    .contactPhone(contact.getContactPhone())
                    .contactFax(contact.getContactFax())
                    .contactEmail(contact.getContactEmail())
                    .contactRemark(contact.getRemark())
                    .build());
            }
        }
        return SupplierDto.builder()
            .id(supplier.getId())
            .version(supplier.getVersion())
            .name(supplier.getName())
            .nameEn(supplier.getNameEn())
            .shortName(supplier.getShortName())
            .isFabric(supplier.getIsFabric())
            .isAccessory(supplier.getIsAccessory())
            .country(supplier.getCountry())
            .region(supplier.getRegion())
            .category(supplier.getCategory())
            .source(supplier.getSource())
            .nature(supplier.getNature())
            .legalRepresentative(supplier.getLegalRepresentative())
            .phone(supplier.getPhone())
            .fax(supplier.getFax())
            .email(supplier.getEmail())
            .unifiedCode(supplier.getUnifiedCode())
            .address(supplier.getAddress())
            .addressEn(supplier.getAddressEn())
            .registerDate(supplier.getRegisterDate())
            .registeredCapital(supplier.getRegisteredCapital())
            .annualSales(supplier.getAnnualSales())
            .employeeNumber(supplier.getEmployeeNumber())
            .companyArea(supplier.getCompanyArea())
            .remark(supplier.getRemark())
            .isGrsCertification(supplier.getIsGrsCertification())
            .isOversea(supplier.getIsOversea())
            .paymentMethod(supplier.getPaymentMethod())
            .swiftCode(supplier.getSwiftCode())
            .bankName(supplier.getBankName())
            .bankAccount(supplier.getBankAccount())
            .bankAddress(supplier.getBankAddress())
            .status(supplier.getStatus())
            .contacts(contactDtos)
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
            .shortName(supplier.getShortName())
            .build();
    }
}

