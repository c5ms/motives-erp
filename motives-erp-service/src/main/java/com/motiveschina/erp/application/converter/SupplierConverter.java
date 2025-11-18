package com.motiveschina.erp.application.converter;

import com.motiveschina.erp.application.model.dto.SupplierContactDto;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierContact;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional(readOnly = true)
public class SupplierConverter {

    public SupplierDto toDto(Supplier supplier) {
        if (supplier == null) {
            return null;
        }
        return SupplierDto.builder()
            .id(supplier.getId())
            .version(supplier.getVersion())
            .supplierCode(supplier.getSupplierCode())
            .supplierName(supplier.getSupplierName())
            .supplierNameEn(supplier.getSupplierNameEn())
            .supplierShortName(supplier.getSupplierShortName())
            .supplierType(supplier.getSupplierType())
            .region(supplier.getRegion())
            .supplierCategory(supplier.getSupplierCategory())
            .supplierSource(supplier.getSupplierSource())
            .supplierNature(supplier.getSupplierNature())
            .legalRepresentative(supplier.getLegalRepresentative())
            .phone(supplier.getPhone())
            .taxNo(supplier.getTaxNo())
            .fax(supplier.getFax())
            .email(supplier.getEmail())
            .address(supplier.getAddress())
            .addressEn(supplier.getAddressEn())
            .registerDate(supplier.getRegisterDate())
            .registeredCapital(supplier.getRegisteredCapital())
            .annualSales(supplier.getAnnualSales())
            .employeeNumber(supplier.getEmployeeNumber())
            .companyArea(supplier.getCompanyArea())
            .companyProfile(supplier.getCompanyProfile())
            .cooperationMainCustomer(supplier.getCooperationMainCustomer())
            .ownedEquipment(supplier.getOwnedEquipment())
            .grsCertification(supplier.getGrsCertification())
            .paymentMethod(supplier.getPaymentMethod())
            .swiftCode(supplier.getSwiftCode())
            .status(supplier.getStatus())
            .isDisabled(supplier.getIsDisabled())
            .disabledDate(supplier.getDisabledDate())
            .contacts(toContactDtos(supplier.getContacts()))
            .build();
    }


    private List<SupplierContactDto> toContactDtos(List<SupplierContact> contacts) {
        return CollectionUtils.emptyIfNull(contacts).stream()
            .map(contact -> SupplierContactDto.builder()
                .id(contact.getId())
                .contactName(contact.getContactName())
                .contactPhone(contact.getContactPhone())
                .contactFax(contact.getContactFax())
                .contactEmail(contact.getContactEmail())
                .build())
            .toList();
    }
}

