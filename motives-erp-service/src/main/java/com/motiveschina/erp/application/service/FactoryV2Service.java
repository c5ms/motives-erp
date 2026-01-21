package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryV2Dto;
import com.motiveschina.erp.application.model.query.FactoryV2Query;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partnerv2.FactoryV2;
import com.motiveschina.erp.domain.common.partnerv2.FactoryV2Filter;
import com.motiveschina.erp.domain.common.partnerv2.FactoryV2Repository;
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
public class FactoryV2Service {

    private final FactoryV2Repository factoryV2Repository;

    @Transactional(rollbackFor = Exception.class)
    public FactoryV2 save(FactoryV2Dto dto) {
        var factory = Optional.ofNullable(dto.getId())
            .map(factoryV2Repository::require)
            .orElseGet(FactoryV2::new);

        AssertionUtils.must(factoryV2Repository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), FactoryV2.DUPLICATED_FACTORY_NAME);
        AssertionUtils.must(factoryV2Repository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), FactoryV2.DUPLICATED_FACTORY_SHORT_NAME);

        factory.setName(dto.getName());
        factory.setNameEn(dto.getNameEn());
        factory.setShortName(dto.getShortName());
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

        factoryV2Repository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var factory = factoryV2Repository.require(id);
        AssertionUtils.must(factory.getStatus() == PartnerStatus.DRAFT, FactoryV2.INVALID_STATUS);
        factoryV2Repository.delete(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryV2 enable(Long id) {
        var factory = factoryV2Repository.require(id);
        factory.enable();
        factoryV2Repository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryV2 disable(Long id) {
        var factory = factoryV2Repository.require(id);
        factory.disable();
        factoryV2Repository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public FactoryV2 submit(Long id) {
        var factory = factoryV2Repository.require(id);
        factory.submit();
        factoryV2Repository.save(factory);
        return factory;
    }

    @Transactional(readOnly = true)
    public Page<FactoryV2> query(FactoryV2Query query, Pageable pageable) {
        var filter = FactoryV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return factoryV2Repository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<FactoryV2> listFactories(FactoryV2Query query, Sort sort) {
        var filter = FactoryV2Filter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return factoryV2Repository.query(filter, sort);
    }
}
