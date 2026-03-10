package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.query.FactoryQuery;
import com.motiveschina.erp.domain.sys.partner.Factory;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FactoryService {

    private final FactoryRepository factoryRepository;
    private final FactoryConverter factoryConverter;

    @Transactional(rollbackFor = Exception.class)
    public FactoryDto save(FactoryDto dto) {
        var factory = Optional.ofNullable(dto.getId())
            .map(factoryRepository::require)
            .orElseGet(Factory::new);

        AssertionUtils.must(factoryRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "加工厂名称已存在");
//        AssertionUtils.must(factoryRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "加工厂简称已存在");

        factory.setName(dto.getName());
        factory.setNameEn(dto.getNameEn());
        factory.setShortName(dto.getShortName());
        factory.setCode(dto.getCode());
        factory.setAddress(dto.getAddress());
        factory.setAddressEn(dto.getAddressEn());
        factory.setPaymentTerm(dto.getPaymentTerm());
        factory.setPaymentMethod(dto.getPaymentMethod());
        factory.setSettlementCurrency(dto.getSettlementCurrency());
        factory.setMonthlyCapacity(dto.getMonthlyCapacity());
        factory.setEmployeeNumber(dto.getEmployeeNumber());
        factory.setPhone(dto.getPhone());
        factory.setHasImportExportRight(dto.getHasImportExportRight());
        factory.setFactoryType(dto.getFactoryType());
        factory.setFactoryArea(dto.getFactoryArea());
        factory.setMajorCustomers(dto.getMajorCustomers());
        factory.setMainProductTypes(dto.getMainProductTypes());
        factory.setAuditQualificationExpiry(dto.getAuditQualificationExpiry());
        factory.setCountry(dto.getCountry());
        factory.setIsOversea(dto.getIsOversea());
        factory.setCanProcessTradeManual(dto.getCanProcessTradeManual());
        factory.setIsSampleFactory(dto.getIsSampleFactory());
        factory.setCanAcceptFullGarmentInvoice(dto.getCanAcceptFullGarmentInvoice());
        factory.setFullGarmentInvoiceRemark(dto.getFullGarmentInvoiceRemark());
        factory.setLegalRepresentative(dto.getLegalRepresentative());
        factory.setTaxNumber(dto.getTaxNumber());
        factory.setLegalRepresentativePhone(dto.getLegalRepresentativePhone());
        factory.setProductionContact(dto.getProductionContact());
        factory.setProductionContactPhone(dto.getProductionContactPhone());
        factory.setProductionContactEmail(dto.getProductionContactEmail());
        factory.setWarehouseContact(dto.getWarehouseContact());
        factory.setWarehouseContactPhone(dto.getWarehouseContactPhone());
        factory.setWarehouseContactEmail(dto.getWarehouseContactEmail());
        factory.setRemark(dto.getRemark());
        factory.setEvaluationResult(dto.getEvaluationResult());
        factory.setBank(dto.getBank());
        factory.setBankAddress(dto.getBankAddress());
        factory.setBankAccount(dto.getBankAccount());
        factory.setSwiftCode(dto.getSwiftCode());

        if (factory.isNew()) {
            factory.setStatus(PartnerStatus.DRAFT);
        }

        factoryRepository.save(factory);
        return factoryConverter.toDto(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var factory = factoryRepository.require(id);
        AssertionUtils.must(factory.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        factoryRepository.delete(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryDto enable(Long id) {
        var factory = factoryRepository.require(id);
        factory.enable();
        factoryRepository.save(factory);
        return factoryConverter.toDto(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryDto disable(Long id) {
        var factory = factoryRepository.require(id);
        factory.disable();
        factoryRepository.save(factory);
        return factoryConverter.toDto(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryDto submit(Long id) {
        var factory = factoryRepository.require(id);
        factory.submit();
        factoryRepository.save(factory);
        return factoryConverter.toDto(factory);
    }

    @Transactional(readOnly = true)
    public Optional<FactoryDto> getById(Long id) {
        return factoryRepository.findById(id).map(factoryConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<FactoryDto> query(FactoryQuery query, Pageable pageable) {
        return factoryRepository.findAll(buildFactorySpec(query), pageable).map(factoryConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<FactoryDto> listFactories(FactoryQuery query, Sort sort) {
        return factoryRepository.findAll(buildFactorySpec(query), sort).stream()
            .map(factoryConverter::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<Factory> buildFactorySpec(FactoryQuery query) {
        return Specifications.query(Factory.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getCode()), (root, q, b) -> b.like(root.get("code"), "%" + query.getCode() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get("shortName"), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }

    @Transactional(readOnly = true)
    public Page<FactoryDto> search(String keyword, Pageable pageable) {
        Specifications<Factory> spec = Specifications.query(Factory.class)
            .and((root, query, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(root.get(Factory.Fields.name), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Factory.Fields.shortName), "%" + keyword + "%"),
                criteriaBuilder.like(root.get(Factory.Fields.code), "%" + keyword + "%")
            ));
        return factoryRepository.findAll(spec.getSpec(), pageable).map(factoryConverter::toDto);
    }
}
