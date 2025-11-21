package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierContact;
import com.motiveschina.erp.domain.common.partner.SupplierFilter;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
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

        AssertionUtils.must(supplierRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Supplier.ERROR_SUPPLIER_NAME_EXISTS);
        AssertionUtils.must(supplierRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Supplier.ERROR_SUPPLIER_SHORT_NAME_EXISTS);

        supplier.setName(dto.getName());
        supplier.setNameEn(dto.getNameEn());
        supplier.setShortName(dto.getShortName());
        supplier.setIsFabric(dto.getIsFabric());
        supplier.setIsAccessory(dto.getIsAccessory());
        supplier.setCountry(dto.getCountry());
        supplier.setRegion(dto.getRegion());
        supplier.setCategory(dto.getCategory());
        supplier.setSource(dto.getSource());
        supplier.setNature(dto.getNature());
        supplier.setLegalRepresentative(dto.getLegalRepresentative());
        supplier.setPhone(dto.getPhone());
        supplier.setFax(dto.getFax());
        supplier.setEmail(dto.getEmail());
        supplier.setUnifiedCode(dto.getUnifiedCode());
        supplier.setAddress(dto.getAddress());
        supplier.setAddressEn(dto.getAddressEn());
        supplier.setRegisterDate(dto.getRegisterDate());
        supplier.setRegisteredCapital(dto.getRegisteredCapital());
        supplier.setAnnualSales(dto.getAnnualSales());
        supplier.setEmployeeNumber(dto.getEmployeeNumber());
        supplier.setCompanyArea(dto.getCompanyArea());
        supplier.setRemark(dto.getRemark());
        supplier.setIsGrsCertification(dto.getIsGrsCertification());
        supplier.setIsOversea(dto.getIsOversea());
        supplier.setPaymentMethod(dto.getPaymentMethod());
        supplier.setSwiftCode(dto.getSwiftCode());

        if (dto.getContacts() != null) {
            List<SupplierContact> contacts = new ArrayList<>();
            for (var contactDto : dto.getContacts()) {
                var contact = supplier.findContact(contactDto.getId())
                    .orElseGet(SupplierContact::new);
                contact.setContactName(contactDto.getContactName());
                contact.setContactPhone(contactDto.getContactPhone());
                contact.setContactFax(contactDto.getContactFax());
                contact.setContactEmail(contactDto.getContactEmail());
                contact.setRemark(contactDto.getContactRemark());
                contacts.add(contact);
            }
            supplier.setContacts(contacts);
        }

        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplier = supplierRepository.require(id);
        supplierRepository.delete(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier enable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.enable();
        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier disable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.disable();
        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public Supplier submit(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.submit();
        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(readOnly = true)
    public Page<Supplier> query(SupplierQuery query, Pageable pageable) {
        var filter = SupplierFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .isFabric(query.getIsFabric())
            .isAccessory(query.getIsAccessory())
            .country(query.getCountry())
            .region(query.getRegion())
            .category(query.getCategory())
            .source(query.getSource())
            .nature(query.getNature())
            .isGrsCertification(query.getIsGrsCertification())
            .isOversea(query.getIsOversea())
            .status(query.getStatus())
            .build();
        return supplierRepository.query(filter, pageable);
    }
}

