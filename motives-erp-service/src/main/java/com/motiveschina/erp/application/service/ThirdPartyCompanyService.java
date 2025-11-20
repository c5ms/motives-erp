package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdPartyCompanyQuery;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompany;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyContact;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyFilter;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyRepository;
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
public class ThirdPartyCompanyService {

    private final ThirdPartyCompanyRepository thirdPartyCompanyRepository;

    @Transactional(rollbackFor = Exception.class)
    public ThirdPartyCompany save(ThirdPartyCompanyDto dto) {
        var thirdPartyCompany = Optional.ofNullable(dto.getId())
            .map(thirdPartyCompanyRepository::require)
            .orElseGet(ThirdPartyCompany::new);

        thirdPartyCompany.setName(dto.getName());
        thirdPartyCompany.setNameEn(dto.getNameEn());
        thirdPartyCompany.setShortName(dto.getShortName());
        thirdPartyCompany.setCountry(dto.getCountry());
        thirdPartyCompany.setRegion(dto.getRegion());
        thirdPartyCompany.setLegalRepresentative(dto.getLegalRepresentative());
        thirdPartyCompany.setUnifiedCode(dto.getUnifiedCode());
        thirdPartyCompany.setAddress(dto.getAddress());
        thirdPartyCompany.setAddressEn(dto.getAddressEn());
        thirdPartyCompany.setPhone(dto.getPhone());
        thirdPartyCompany.setFax(dto.getFax());
        thirdPartyCompany.setEmail(dto.getEmail());
        thirdPartyCompany.setBankName(dto.getBankName());
        thirdPartyCompany.setBankAddress(dto.getBankAddress());
        thirdPartyCompany.setSwiftCode(dto.getSwiftCode());
        thirdPartyCompany.setBankAccount(dto.getBankAccount());
        thirdPartyCompany.setRemark(dto.getRemark());
        thirdPartyCompany.setStatus(dto.getStatus());

        if (CollectionUtils.isNotEmpty(dto.getContacts())) {
            List<ThirdPartyCompanyContact> contacts = dto.getContacts().stream()
                .map(contactDto -> {
                    ThirdPartyCompanyContact contact = new ThirdPartyCompanyContact();
                    contact.setContactName(contactDto.getContactName());
                    contact.setContactPhone(contactDto.getContactPhone());
                    contact.setContactFax(contactDto.getContactFax());
                    contact.setContactEmail(contactDto.getContactEmail());
                    return contact;
                })
                .collect(Collectors.toList());
            thirdPartyCompany.setContacts(contacts);
        }

        thirdPartyCompanyRepository.save(thirdPartyCompany);
        return thirdPartyCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var thirdPartyCompany = thirdPartyCompanyRepository.require(id);
        thirdPartyCompanyRepository.delete(thirdPartyCompany);
    }

    @Transactional(readOnly = true)
    public Page<ThirdPartyCompany> query(ThirdPartyCompanyQuery query, Pageable pageable) {
        var filter = ThirdPartyCompanyFilter.builder()
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return thirdPartyCompanyRepository.query(filter, pageable);
    }
}

