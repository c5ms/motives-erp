package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.LogisticsCompanyDto;
import com.motiveschina.erp.application.model.query.LogisticsCompanyQuery;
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
public class LogisticsCompanyService {

    private final LogisticsCompanyRepository logisticsCompanyRepository;

    @Transactional(rollbackFor = Exception.class)
    public LogisticsCompany save(LogisticsCompanyDto dto) {
        var logisticsCompany = Optional.ofNullable(dto.getId())
            .map(logisticsCompanyRepository::require)
            .orElseGet(LogisticsCompany::new);

        AssertionUtils.must(logisticsCompanyRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), LogisticsCompany.DUPLICATE_NAME);
        AssertionUtils.must(logisticsCompanyRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), LogisticsCompany.DUPLICATE_SHORT_NAME);

        // 基础信息
        logisticsCompany.setName(dto.getName());
        logisticsCompany.setNameEn(dto.getNameEn());
        logisticsCompany.setShortName(dto.getShortName());
        logisticsCompany.setCountry(dto.getCountry());
        logisticsCompany.setRegion(dto.getRegion());
        logisticsCompany.setLegalRepresentative(dto.getLegalRepresentative());
        logisticsCompany.setRegisteredCapital(dto.getRegisteredCapital());
        logisticsCompany.setUnifiedCode(dto.getUnifiedCode());

        // 联系信息
        logisticsCompany.setPhone(dto.getPhone());
        logisticsCompany.setFax(dto.getFax());
        logisticsCompany.setEmail(dto.getEmail());

        // 地址信息
        logisticsCompany.setAddress(dto.getAddress());
        logisticsCompany.setAddressEn(dto.getAddressEn());

        // 财务信息
        logisticsCompany.setBankName(dto.getBankName());
        logisticsCompany.setBankAddress(dto.getBankAddress());
        logisticsCompany.setSwiftCode(dto.getSwiftCode());
        logisticsCompany.setBankAccount(dto.getBankAccount());

        // 状态信息
        logisticsCompany.setStatus(dto.getStatus());

        // 备注
        logisticsCompany.setRemark(dto.getRemark());


        if (logisticsCompany.isNew()) {
            logisticsCompany.setStatus(PartnerStatus.DRAFT);
        }

        logisticsCompany.setContacts(Optional.ofNullable(dto.getContacts()).orElseGet(Collections::emptyList).stream().map(contactDto -> {
            var contact = logisticsCompany.findContact(contactDto.getId()).orElseGet(LogisticsCompanyContact::new);

            contact.setContactName(contactDto.getContactName());
            contact.setContactPhone(contactDto.getContactPhone());
            contact.setContactFax(contactDto.getContactFax());
            contact.setContactEmail(contactDto.getContactEmail());
            contact.setRemark(contactDto.getRemark());

            return contact;
        }).toList());

        logisticsCompanyRepository.save(logisticsCompany);
        return logisticsCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var logisticsCompany = logisticsCompanyRepository.require(id);
        AssertionUtils.must(logisticsCompany.getStatus() == com.motiveschina.erp.domain.common.partner.PartnerStatus.DRAFT, LogisticsCompany.INVALID_STATUS);
        logisticsCompanyRepository.delete(logisticsCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsCompany submit(Long id) {
        var logisticsCompany = logisticsCompanyRepository.require(id);
        logisticsCompany.submit();
        logisticsCompanyRepository.save(logisticsCompany);
        return logisticsCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsCompany enable(Long id) {
        var logisticsCompany = logisticsCompanyRepository.require(id);
        logisticsCompany.enable();
        logisticsCompanyRepository.save(logisticsCompany);
        return logisticsCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public LogisticsCompany disable(Long id) {
        var logisticsCompany = logisticsCompanyRepository.require(id);
        logisticsCompany.disable();
        logisticsCompanyRepository.save(logisticsCompany);
        return logisticsCompany;
    }

    @Transactional(readOnly = true)
    public Page<LogisticsCompany> query(LogisticsCompanyQuery query, Pageable pageable) {
        var filter = LogisticsCompanyFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return logisticsCompanyRepository.query(filter, pageable);
    }
}

