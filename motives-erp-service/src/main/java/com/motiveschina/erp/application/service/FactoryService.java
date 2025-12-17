package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.query.FactoryQuery;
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
public class FactoryService {

    private final FactoryRepository factoryRepository;

    @Transactional(rollbackFor = Exception.class)
    public Factory save(FactoryDto dto) {
        var factory = Optional.ofNullable(dto.getId())
            .map(factoryRepository::require)
            .orElseGet(Factory::new);

        AssertionUtils.must(factoryRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Factory.DUPLICATED_FACTORY_NAME);
        AssertionUtils.must(factoryRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Factory.DUPLICATED_FACTORY_SHORT_NAME);

        // 基础信息
        factory.setName(dto.getName());
        factory.setNameEn(dto.getNameEn());
        factory.setShortName(dto.getShortName());
        factory.setCountry(dto.getCountry());
        factory.setRegion(dto.getRegion());
        factory.setLegalRepresentative(dto.getLegalRepresentative());
        factory.setUnifiedCode(dto.getUnifiedCode());
        factory.setType(dto.getType());

        // 联系信息
        factory.setPhone(dto.getPhone());
        factory.setFax(dto.getFax());
        factory.setEmail(dto.getEmail());

        // 地址信息
        factory.setAddress(dto.getAddress());
        factory.setAddressEn(dto.getAddressEn());

        // 公司信息
        factory.setCooperationDate(dto.getCooperationDate());
        factory.setIsOversea(dto.getIsOversea());
        factory.setImportExportRight(dto.getImportExportRight());

        // 财务信息
        factory.setPaymentMethod(dto.getPaymentMethod());
        factory.setPaymentTerm(dto.getPaymentTerm());
        factory.setBank(dto.getBank());
        factory.setBankAddress(dto.getBankAddress());
        factory.setBankAccount(dto.getBankAccount());
        factory.setSwiftCode(dto.getSwiftCode());

        // 备注
        factory.setRemark(dto.getRemark());

        if (factory.isNew()) {
            factory.setStatus(PartnerStatus.DRAFT);
        }

        factory.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = factory.findContact(contactDto.getId()).orElseGet(FactoryContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getContactRemark());

            return contact;
        }).toList());

        factoryRepository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var factory = factoryRepository.require(id);
        AssertionUtils.must(factory.getStatus() == PartnerStatus.DRAFT, Factory.INVALID_STATUS);
        factoryRepository.delete(factory);
    }

    @Transactional(rollbackFor = Exception.class)
    public Factory enable(Long id) {
        var factory = factoryRepository.require(id);
        factory.enable();
        factoryRepository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public Factory disable(Long id) {
        var factory = factoryRepository.require(id);
        factory.disable();
        factoryRepository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public Factory submit(Long id) {
        var factory = factoryRepository.require(id);
        factory.submit();
        factoryRepository.save(factory);
        return factory;
    }

    @Transactional(readOnly = true)
    public Page<Factory> query(FactoryQuery query, Pageable pageable) {
        var filter = FactoryFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return factoryRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public List<Factory> listFactories(FactoryQuery query, Sort sort) {
        var filter = FactoryFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return factoryRepository.query(filter, sort);
    }
}

