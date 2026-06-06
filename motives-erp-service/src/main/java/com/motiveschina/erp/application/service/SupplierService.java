package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.SupplierConverter;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.domain.sys.partner.Supplier;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierConverter supplierConverter;

    @Transactional(rollbackFor = Exception.class)
    public SupplierDto save(SupplierDto dto) {
        var supplier = Optional.ofNullable(dto.getId())
            .map(supplierRepository::require)
            .orElseGet(Supplier::new);

        AssertionUtils.must(supplierRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "供应商名称已存在");
        AssertionUtils.must(supplierRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "供应商简称已存在");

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
        supplier.setAdvancePaymentRatio(dto.getAdvancePaymentRatio());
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
        supplier.setRegion(dto.getRegion());
        supplier.setBank(dto.getBank());
        supplier.setBankAddress(dto.getBankAddress());
        supplier.setBankAccount(dto.getBankAccount());
        supplier.setSwiftCode(dto.getSwiftCode());
        supplier.setRemark(dto.getRemark());

        if (supplier.isNew()) {
            supplier.setStatus(PartnerStatus.DRAFT);
        }

        supplierRepository.save(supplier);
        return supplierConverter.toDto(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var supplier = supplierRepository.require(id);
        AssertionUtils.must(supplier.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        supplierRepository.delete(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierDto enable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.enable();
        supplierRepository.save(supplier);
        return supplierConverter.toDto(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierDto disable(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.disable();
        supplierRepository.save(supplier);
        return supplierConverter.toDto(supplier);
    }

    @Transactional(rollbackFor = Exception.class)
    public SupplierDto submit(Long id) {
        var supplier = supplierRepository.require(id);
        supplier.submit();
        supplierRepository.save(supplier);
        return supplierConverter.toDto(supplier);
    }

    @Transactional(readOnly = true)
    public Optional<SupplierDto> getById(Long id) {
        return supplierRepository.findById(id).map(supplierConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SupplierDto> query(SupplierQuery query, Pageable pageable) {
        var spec = Specifications.query(Supplier.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getCode()), (root, q, b) -> b.like(root.get("code"), "%" + query.getCode() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get("shortName"), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
        return supplierRepository.findAll(spec, pageable).map(supplierConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<SupplierDto> search(String keyword, Pageable pageable) {
        Specifications<Supplier> spec = Specifications.query(Supplier.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(Supplier.Fields.name), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Supplier.Fields.shortName), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Supplier.Fields.code), "%" + keyword + "%")
            ));
        return supplierRepository.findAll(spec.getSpec(), pageable).map(supplierConverter::toDto);
    }

}
