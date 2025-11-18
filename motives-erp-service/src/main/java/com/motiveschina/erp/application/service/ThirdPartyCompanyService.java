package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdPartyCompanyQuery;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompany;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyFilter;
import com.motiveschina.erp.domain.common.partner.ThirdPartyCompanyRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        thirdPartyCompany.setFullName(dto.getFullName());
        thirdPartyCompany.setFullNameEn(dto.getFullNameEn());
        thirdPartyCompany.setShortName(dto.getShortName());
        thirdPartyCompany.setCountry(dto.getCountry());
        thirdPartyCompany.setRegion(dto.getRegion());
        thirdPartyCompany.setLegalRepresentative(dto.getLegalRepresentative());
        thirdPartyCompany.setUnifiedCode(dto.getUnifiedCode());
        thirdPartyCompany.setAddress(dto.getAddress());
        thirdPartyCompany.setAddressEn(dto.getAddressEn());
        thirdPartyCompany.setPhone(dto.getPhone());
        thirdPartyCompany.setFax(dto.getFax());
        thirdPartyCompany.setContactPerson(dto.getContactPerson());
        thirdPartyCompany.setEmail(dto.getEmail());
        thirdPartyCompany.setBankName(dto.getBankName());
        thirdPartyCompany.setBankAddress(dto.getBankAddress());
        thirdPartyCompany.setSwiftCode(dto.getSwiftCode());
        thirdPartyCompany.setBankAccount(dto.getBankAccount());
        thirdPartyCompany.setRemarks(dto.getRemarks());
        thirdPartyCompany.setIsDisabled(dto.getIsDisabled());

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
            .fullName(query.getFullName())
            .isDisabled(query.getIsDisabled())
            .build();
        return thirdPartyCompanyRepository.query(filter, pageable);
    }

    @Transactional(readOnly = true)
    public boolean existsFullName(String fullName, Long id) {
        if (StringUtils.isBlank(fullName)) {
            return false;
        }
        if (id == null) {
            return thirdPartyCompanyRepository.existsByFullName(fullName);
        }
        return thirdPartyCompanyRepository.existsByFullNameAndIdNot(fullName, id);
    }
}


