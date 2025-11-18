package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierContact;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.domain.shared.enums.PartnerStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional(rollbackFor = Exception.class)
    public Supplier save(SupplierDto dto) {
        var supplier = Optional.ofNullable(dto.getId())
            .map(supplierRepository::require)
            .orElseGet(Supplier::new);

        if (Objects.isNull(dto.getId())){
            AssertionUtils.mustNot(supplierRepository.findSupplierBySupplierName(dto.getSupplierName()).isPresent(), Supplier.ERROR_SUPPLIER_NAME_EXISTS);
            supplier.setStatus(PartnerStatus.DRAFT);
        }

        supplier.setSupplierCode(dto.getSupplierCode());
        supplier.setSupplierName(dto.getSupplierName());
        supplier.setSupplierNameEn(dto.getSupplierNameEn());
        supplier.setSupplierShortName(dto.getSupplierShortName());
        supplier.setSupplierType(dto.getSupplierType());
        supplier.setRegion(dto.getRegion());
        supplier.setSupplierCategory(dto.getSupplierCategory());
        supplier.setSupplierSource(dto.getSupplierSource());
        supplier.setSupplierNature(dto.getSupplierNature());
        supplier.setLegalRepresentative(dto.getLegalRepresentative());
        supplier.setPhone(dto.getPhone());
        supplier.setTaxNo(dto.getTaxNo());
        supplier.setFax(dto.getFax());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setAddressEn(dto.getAddressEn());
        supplier.setRegisterDate(dto.getRegisterDate());
        supplier.setRegisteredCapital(dto.getRegisteredCapital());
        supplier.setAnnualSales(dto.getAnnualSales());
        supplier.setEmployeeNumber(dto.getEmployeeNumber());
        supplier.setCompanyArea(dto.getCompanyArea());
        supplier.setCompanyProfile(dto.getCompanyProfile());
        supplier.setCooperationMainCustomer(dto.getCooperationMainCustomer());
        supplier.setOwnedEquipment(dto.getOwnedEquipment());
        supplier.setGrsCertification(dto.getGrsCertification());
        supplier.setPaymentMethod(dto.getPaymentMethod());
        supplier.setSwiftCode(dto.getSwiftCode());
        supplier.setContacts(CollectionUtils.emptyIfNull(dto.getContacts()).stream().map(contactDto -> {
            var contact = supplier.findContact(contactDto.getId()).orElseGet(SupplierContact::new);
            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            return contact;
        }).toList());

        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplier = supplierRepository.require(id);
        supplierRepository.delete(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier disable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.disable();
        return supplierRepository.save(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier enable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.enable();
        return supplierRepository.save(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier submit(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.submit();
        return supplierRepository.save(supplier);
    }
}

