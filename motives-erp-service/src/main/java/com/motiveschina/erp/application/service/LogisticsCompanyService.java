package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.LogisticsCompanyDto;
import com.motiveschina.erp.application.model.query.LogisticsCompanyQuery;
import com.motiveschina.erp.domain.common.partner.LogisticsCompany;
import com.motiveschina.erp.domain.common.partner.LogisticsCompanyContact;
import com.motiveschina.erp.domain.common.partner.LogisticsCompanyFilter;
import com.motiveschina.erp.domain.common.partner.LogisticsCompanyRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogisticsCompanyService {

    private final LogisticsCompanyRepository logisticsCompanyRepository;

    @Transactional(rollbackFor = Exception.class)
    public LogisticsCompany save(LogisticsCompanyDto dto) {
        var logisticsCompany = Optional.ofNullable(dto.getId())
            .map(logisticsCompanyRepository::require)
            .orElseGet(LogisticsCompany::new);

        if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getName())) {
            var existingByName = logisticsCompanyRepository.queryOne(LogisticsCompanyFilter.builder()
                .name(dto.getName())
                .excludeId(dto.getId())
                .build());
            AssertionUtils.must(existingByName.isEmpty(), LogisticsCompany.DUPLICATE_NAME);
        }

        if (org.apache.commons.lang3.StringUtils.isNotBlank(dto.getShortName())) {
            var existingByShortName = logisticsCompanyRepository.queryOne(LogisticsCompanyFilter.builder()
                .shortName(dto.getShortName())
                .excludeId(dto.getId())
                .build());
            AssertionUtils.must(existingByShortName.isEmpty(), LogisticsCompany.DUPLICATE_SHORT_NAME);
        }

        logisticsCompany.setName(dto.getName());
        logisticsCompany.setNameEn(dto.getNameEn());
        logisticsCompany.setShortName(dto.getShortName());
        logisticsCompany.setCountry(dto.getCountry());
        logisticsCompany.setRegion(dto.getRegion());
        logisticsCompany.setLegalRepresentative(dto.getLegalRepresentative());
        logisticsCompany.setRegisteredCapital(dto.getRegisteredCapital());
        logisticsCompany.setUnifiedCode(dto.getUnifiedCode());
        logisticsCompany.setAddress(dto.getAddress());
        logisticsCompany.setAddressEn(dto.getAddressEn());
        logisticsCompany.setPhone(dto.getPhone());
        logisticsCompany.setFax(dto.getFax());
        logisticsCompany.setEmail(dto.getEmail());
        logisticsCompany.setBankName(dto.getBankName());
        logisticsCompany.setBankAddress(dto.getBankAddress());
        logisticsCompany.setSwiftCode(dto.getSwiftCode());
        logisticsCompany.setBankAccount(dto.getBankAccount());
        logisticsCompany.setRemark(dto.getRemark());
        logisticsCompany.setStatus(dto.getStatus());

        if (CollectionUtils.isNotEmpty(dto.getContacts())) {
            List<LogisticsCompanyContact> contacts = dto.getContacts().stream()
                .map(contactDto -> {
                    LogisticsCompanyContact contact = new LogisticsCompanyContact();
                    contact.setContactName(contactDto.getContactName());
                    contact.setContactPhone(contactDto.getContactPhone());
                    contact.setContactFax(contactDto.getContactFax());
                    contact.setContactEmail(contactDto.getContactEmail());
                    contact.setRemark(contactDto.getRemark());
                    return contact;
                })
                .collect(Collectors.toList());
            logisticsCompany.setContacts(contacts);
        }

        logisticsCompanyRepository.save(logisticsCompany);
        return logisticsCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var logisticsCompany = logisticsCompanyRepository.require(id);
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
            .status(query.getStatus())
            .build();
        return logisticsCompanyRepository.query(filter, pageable);
    }
}

