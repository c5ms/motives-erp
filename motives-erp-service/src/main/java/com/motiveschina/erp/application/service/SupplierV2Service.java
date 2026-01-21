package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.SupplierV2Dto;
import com.motiveschina.erp.application.model.query.SupplierV2Query;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partnerv2.SupplierV2;
import com.motiveschina.erp.domain.common.partnerv2.SupplierV2Filter;
import com.motiveschina.erp.domain.common.partnerv2.SupplierV2Repository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SupplierV2Service {

    private final SupplierV2Repository supplierV2Repository;

    @Transactional(rollbackFor = Exception.class)
    public SupplierV2 save(SupplierV2Dto dto) {
        var supplier = Optional.ofNullable(dto.getId())
            .map(supplierV2Repository::require)
            .orElseGet(SupplierV2::new);

        AssertionUtils.must(supplierV2Repository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), SupplierV2.DUPLICATED_SUPPLIER_NAME);
        AssertionUtils.must(supplierV2Repository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), SupplierV2.DUPLICATED_SUPPLIER_SHORT_NAME);

        supplier.setName(dto.getName());
        supplier.setNameEn(dto.getNameEn());
        supplier.setShortName(dto.getShortName());
        supplier.setDevelopmentChannel(dto.getDevelopmentChannel());
        supplier.setIsFabric(dto.getIsFabric());
        supplier.setIsAccessory(dto.getIsAccessory());
        supplier.setIsBulk(dto.getIsBulk());
        supplier.setIsSample(dto.getIsSample());
        supplier.setRequiresAdvancePayment(dto.getRequiresAdvancePayment());
        supplier.setNature(dto.getNature());
        supplier.setLegalRepresentative(dto.getLegalRepresentative());
        supplier.setPhone(dto.getPhone());
        supplier.setTaxNumber(dto.getTaxNumber());
        supplier.setAddress(dto.getAddress());
        supplier.setAddressEn(dto.getAddressEn());
        supplier.setRegisterDate(dto.getRegisterDate());
        supplier.setRegisteredCapital(dto.getRegisteredCapital());
        supplier.setAnnualSales(dto.getAnnualSales());
        supplier.setEmployeeNumber(dto.getEmployeeNumber());
        supplier.setContactName(dto.getContactName());
        supplier.setContactPhone(dto.getContactPhone());
        supplier.setContactEmail(dto.getContactEmail());
        supplier.setCompanyProfile(dto.getCompanyProfile());
        supplier.setMajorCustomers(dto.getMajorCustomers());
        supplier.setIsGrsCertification(dto.getIsGrsCertification());
        supplier.setPaymentMethod(dto.getPaymentMethod());
        supplier.setPaymentTerm(dto.getPaymentTerm());
        supplier.setSettlementCurrency(dto.getSettlementCurrency());
        supplier.setCountry(dto.getCountry());
        supplier.setIsOversea(dto.getIsOversea());
        supplier.setBank(dto.getBank());
        supplier.setBankAddress(dto.getBankAddress());
        supplier.setBankAccount(dto.getBankAccount());
        supplier.setSwiftCode(dto.getSwiftCode());
        supplier.setRemark(dto.getRemark());

        if (supplier.isNew()) {
            supplier.setStatus(PartnerStatus.DRAFT);
        }

        supplierV2Repository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplier = supplierV2Repository.require(id);
        AssertionUtils.must(supplier.getStatus() == PartnerStatus.DRAFT, SupplierV2.INVALID_STATUS);
        supplierV2Repository.delete(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierV2 enable(Long id) {
        var supplier = supplierV2Repository.require(id);
        supplier.enable();
        supplierV2Repository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierV2 disable(Long id) {
        var supplier = supplierV2Repository.require(id);
        supplier.disable();
        supplierV2Repository.save(supplier);
        return supplier;
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierV2 submit(Long id) {
        var supplier = supplierV2Repository.require(id);
        supplier.submit();
        supplierV2Repository.save(supplier);
        return supplier;
    }

    @Transactional(readOnly = true)
    public Page<SupplierV2> query(SupplierV2Query query, Pageable pageable) {
        var filter = SupplierV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return supplierV2Repository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<SupplierV2> listSuppliers(SupplierV2Query query, Sort sort) {
        var filter = SupplierV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return supplierV2Repository.query(filter, sort);
    }
}
