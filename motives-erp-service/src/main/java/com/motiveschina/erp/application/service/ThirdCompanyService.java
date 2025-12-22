package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdCompanyQuery;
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
public class ThirdCompanyService {

    private final ThirdCompanyRepository thirdCompanyRepository;

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompany save(ThirdCompanyDto dto) {
        var thirdCompany = Optional.ofNullable(dto.getId())
            .map(thirdCompanyRepository::require)
            .orElseGet(ThirdCompany::new);

        AssertionUtils.must(thirdCompanyRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), ThirdCompany.DUPLICATE_NAME);
        AssertionUtils.must(thirdCompanyRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), ThirdCompany.DUPLICATE_SHORT_NAME);

        // 基础信息
        thirdCompany.setName(dto.getName());
        thirdCompany.setNameEn(dto.getNameEn());
        thirdCompany.setShortName(dto.getShortName());
        thirdCompany.setCountry(dto.getCountry());
        thirdCompany.setRegion(dto.getRegion());
        thirdCompany.setLegalRepresentative(dto.getLegalRepresentative());
        thirdCompany.setUnifiedCode(dto.getUnifiedCode());

        // 联系信息
        thirdCompany.setPhone(dto.getPhone());
        thirdCompany.setFax(dto.getFax());
        thirdCompany.setEmail(dto.getEmail());

        // 地址信息
        thirdCompany.setAddress(dto.getAddress());
        thirdCompany.setAddressEn(dto.getAddressEn());

        // 财务信息
        thirdCompany.setBankName(dto.getBankName());
        thirdCompany.setBankAddress(dto.getBankAddress());
        thirdCompany.setSwiftCode(dto.getSwiftCode());
        thirdCompany.setBankAccount(dto.getBankAccount());

        // 状态信息
        thirdCompany.setStatus(dto.getStatus());

        // 备注
        thirdCompany.setRemark(dto.getRemark());

        if (thirdCompany.isNew()) {
            thirdCompany.setStatus(PartnerStatus.DRAFT);
        }

        thirdCompany.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = thirdCompany.findContact(contactDto.getId()).orElseGet(ThirdCompanyContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getRemark());

            return contact;
        }).toList());

        thirdCompanyRepository.save(thirdCompany);
        return thirdCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        AssertionUtils.must(thirdCompany.getStatus() == com.motiveschina.erp.domain.common.partner.PartnerStatus.DRAFT, ThirdCompany.INVALID_STATUS);
        thirdCompanyRepository.delete(thirdCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompany submit(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.submit();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompany enable(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.enable();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompany disable(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.disable();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompany;
    }

    @Transactional(readOnly = true)
    public Page<ThirdCompany> query(ThirdCompanyQuery query, Pageable pageable) {
        var filter = ThirdCompanyFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return thirdCompanyRepository.query(filter, pageable);
    }
}
