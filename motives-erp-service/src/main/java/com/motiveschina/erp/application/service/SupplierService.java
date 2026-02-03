package com.motiveschina.erp.application.service;

import cn.hutool.core.util.NumberUtil;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partner.Supplier;
import com.motiveschina.erp.domain.common.partner.SupplierFilter;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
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
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional(rollbackFor = Exception.class)
    public Supplier save(SupplierDto dto) {
        var supplier = Optional.ofNullable(dto.getId())
            .map(supplierRepository::require)
            .orElseGet(Supplier::new);

        AssertionUtils.must(supplierRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Supplier.DUPLICATED_SUPPLIER_NAME);
        AssertionUtils.must(supplierRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Supplier.DUPLICATED_SUPPLIER_SHORT_NAME);

        supplier.setName(dto.getName());
        supplier.setCode(dto.getCode());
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
    public Page<Supplier> search(String keyword, Pageable pageable) {
        Specifications<Supplier> spec = Specifications.query(Supplier.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(Supplier.Fields.name), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Supplier.Fields.shortName), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Supplier.Fields.code), "%" + keyword + "%")
            ));
        return supplierRepository.findAll(spec.getSpec(), pageable);
    }

}
