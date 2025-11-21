package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.query.FactoryQuery;
import com.motiveschina.erp.domain.common.partner.Factory;
import com.motiveschina.erp.domain.common.partner.FactoryContact;
import com.motiveschina.erp.domain.common.partner.FactoryFilter;
import com.motiveschina.erp.domain.common.partner.FactoryRepository;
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
public class FactoryService {

    private final FactoryRepository factoryRepository;

    @Transactional(rollbackFor = Exception.class)
    public Factory save(FactoryDto dto) {
        var factory = Optional.ofNullable(dto.getId())
            .map(factoryRepository::require)
            .orElseGet(Factory::new);

        AssertionUtils.must(factoryRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Factory.ERROR_FACTORY_NAME_EXISTS);
        AssertionUtils.must(factoryRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Factory.ERROR_FACTORY_SHORT_NAME_EXISTS);

        factory.setName(dto.getName());
        factory.setNameEn(dto.getNameEn());
        factory.setShortName(dto.getShortName());
        factory.setAddress(dto.getAddress());
        factory.setAddressEn(dto.getAddressEn());
        factory.setCountry(dto.getCountry());
        factory.setRegion(dto.getRegion());
        factory.setLegalRepresentative(dto.getLegalRepresentative());
        factory.setPhone(dto.getPhone());
        factory.setFax(dto.getFax());
        factory.setEmail(dto.getEmail());
        factory.setUnifiedCode(dto.getUnifiedCode());
        factory.setPaymentMethod(dto.getPaymentMethod());
        factory.setType(dto.getType());
        factory.setCooperationDate(dto.getCooperationDate());
        factory.setRemark(dto.getRemark());
        factory.setBank(dto.getBank());
        factory.setBankAddress(dto.getBankAddress());
        factory.setBankAccount(dto.getBankAccount());
        factory.setSwiftCode(dto.getSwiftCode());
        factory.setIsOversea(dto.getIsOversea());
        factory.setImportExportRight(dto.getImportExportRight());
        factory.setPaymentTerm(dto.getPaymentTerm());

        if (dto.getContacts() != null) {
            List<FactoryContact> contacts = new ArrayList<>();
            for (var contactDto : dto.getContacts()) {
                var contact = factory.findContact(contactDto.getId())
                    .orElseGet(FactoryContact::new);
                contact.setContactName(contactDto.getContactName());
                contact.setContactPhone(contactDto.getContactPhone());
                contact.setContactFax(contactDto.getContactFax());
                contact.setContactEmail(contactDto.getContactEmail());
                contact.setRemark(contactDto.getContactRemark());
                contacts.add(contact);
            }
            factory.setContacts(contacts);
        }

        factoryRepository.save(factory);
        return factory;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var factory = factoryRepository.require(id);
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
            .country(query.getCountry())
            .region(query.getRegion())
            .type(query.getType())
            .isOversea(query.getIsOversea())
            .importExportRight(query.getImportExportRight())
            .status(query.getStatus())
            .build();
        return factoryRepository.query(filter, pageable);
    }
}

