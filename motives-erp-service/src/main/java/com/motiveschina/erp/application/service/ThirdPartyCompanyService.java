package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdPartyCompanyQuery;
import com.motiveschina.erp.domain.common.partner.*;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ThirdPartyCompanyService {

    private final ThirdPartyCompanyRepository thirdPartyCompanyRepository;

    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyCompany save(ThirdPartyCompanyDto dto) {
        var thirdPartyCompany = Optional.ofNullable(dto.getId())
            .map(thirdPartyCompanyRepository::require)
            .orElseGet(ThirdPartyCompany::new);

        AssertionUtils.must(thirdPartyCompanyRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), ThirdPartyCompany.DUPLICATE_NAME);
        AssertionUtils.must(thirdPartyCompanyRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), ThirdPartyCompany.DUPLICATE_SHORT_NAME);

        // 基础信息
        thirdPartyCompany.setName(dto.getName());
        thirdPartyCompany.setNameEn(dto.getNameEn());
        thirdPartyCompany.setShortName(dto.getShortName());
        thirdPartyCompany.setCountry(dto.getCountry());
        thirdPartyCompany.setRegion(dto.getRegion());
        thirdPartyCompany.setLegalRepresentative(dto.getLegalRepresentative());
        thirdPartyCompany.setUnifiedCode(dto.getUnifiedCode());

        // 联系信息
        thirdPartyCompany.setPhone(dto.getPhone());
        thirdPartyCompany.setFax(dto.getFax());
        thirdPartyCompany.setEmail(dto.getEmail());

        // 地址信息
        thirdPartyCompany.setAddress(dto.getAddress());
        thirdPartyCompany.setAddressEn(dto.getAddressEn());

        // 财务信息
        thirdPartyCompany.setBankName(dto.getBankName());
        thirdPartyCompany.setBankAddress(dto.getBankAddress());
        thirdPartyCompany.setSwiftCode(dto.getSwiftCode());
        thirdPartyCompany.setBankAccount(dto.getBankAccount());

        // 状态信息
        thirdPartyCompany.setStatus(dto.getStatus());

        // 备注
        thirdPartyCompany.setRemark(dto.getRemark());

        if (thirdPartyCompany.isNew()) {
            thirdPartyCompany.setStatus(PartnerStatus.DRAFT);
        }

        thirdPartyCompany.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = thirdPartyCompany.findContact(contactDto.getId()).orElseGet(ThirdPartyCompanyContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getRemark());

            return contact;
        }).toList());

        thirdPartyCompanyRepository.save(thirdPartyCompany);
        return thirdPartyCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var thirdPartyCompany = thirdPartyCompanyRepository.require(id);
        AssertionUtils.must(thirdPartyCompany.getStatus() == com.motiveschina.erp.domain.common.partner.PartnerStatus.DRAFT, ThirdPartyCompany.INVALID_STATUS);
        thirdPartyCompanyRepository.delete(thirdPartyCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyCompany submit(Long id) {
        var thirdPartyCompany = thirdPartyCompanyRepository.require(id);
        thirdPartyCompany.submit();
        thirdPartyCompanyRepository.save(thirdPartyCompany);
        return thirdPartyCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyCompany enable(Long id) {
        var thirdPartyCompany = thirdPartyCompanyRepository.require(id);
        thirdPartyCompany.enable();
        thirdPartyCompanyRepository.save(thirdPartyCompany);
        return thirdPartyCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyCompany disable(Long id) {
        var thirdPartyCompany = thirdPartyCompanyRepository.require(id);
        thirdPartyCompany.disable();
        thirdPartyCompanyRepository.save(thirdPartyCompany);
        return thirdPartyCompany;
    }

    @Transactional(readOnly = true)
    public Page<ThirdPartyCompany> query(ThirdPartyCompanyQuery query, Pageable pageable) {
        var filter = ThirdPartyCompanyFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return thirdPartyCompanyRepository.query(filter, pageable);
    }
}

