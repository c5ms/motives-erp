package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.domain.common.partner.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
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

        // 基础信息
        supplier.setName(dto.getName());
        supplier.setNameEn(dto.getNameEn());
        supplier.setShortName(dto.getShortName());
        supplier.setCountry(dto.getCountry());
        supplier.setRegion(dto.getRegion());
        supplier.setCategory(dto.getCategory());
        supplier.setSource(dto.getSource());
        supplier.setNature(dto.getNature());

        // 联系信息
        supplier.setLegalRepresentative(dto.getLegalRepresentative());
        supplier.setPhone(dto.getPhone());
        supplier.setFax(dto.getFax());
        supplier.setEmail(dto.getEmail());
        supplier.setUnifiedCode(dto.getUnifiedCode());

        // 地址信息
        supplier.setAddress(dto.getAddress());
        supplier.setAddressEn(dto.getAddressEn());

        // 公司信息
        supplier.setRegisterDate(dto.getRegisterDate());
        supplier.setRegisteredCapital(dto.getRegisteredCapital());
        supplier.setAnnualSales(dto.getAnnualSales());
        supplier.setEmployeeNumber(dto.getEmployeeNumber());
        supplier.setCompanyArea(dto.getCompanyArea());

        // 供应商特有字段
        supplier.setIsFabric(dto.getIsFabric());
        supplier.setIsAccessory(dto.getIsAccessory());
        supplier.setIsGrsCertification(dto.getIsGrsCertification());
        supplier.setIsOversea(dto.getIsOversea());

        // 财务信息
        supplier.setPaymentMethod(dto.getPaymentMethod());
        supplier.setSwiftCode(dto.getSwiftCode());
        supplier.setBankName(dto.getBankName());
        supplier.setBankAccount(dto.getBankAccount());
        supplier.setBankAddress(dto.getBankAddress());

        // 备注
        supplier.setRemark(dto.getRemark());

        if (supplier.isNew()) {
            supplier.setStatus(PartnerStatus.DRAFT);
        }

        supplier.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = supplier.findContact(contactDto.getId()).orElseGet(SupplierContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getContactRemark());

            return contact;
        }).toList());

        supplierRepository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplier = supplierRepository.require(id);
        AssertionUtils.must(supplier.getStatus() == PartnerStatus.DRAFT, Supplier.INVALID_STATUS);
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
            .status(query.getStatus())
            .build();
        return supplierRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Supplier> list(SupplierQuery query, Sort sort) {
        var filter = SupplierFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return supplierRepository.query(filter, sort);
    }
}

