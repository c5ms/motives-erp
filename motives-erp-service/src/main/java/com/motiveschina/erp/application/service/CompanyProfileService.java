package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CompanyProfileDto;
import com.motiveschina.erp.application.model.query.CompanyProfileQuery;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.company.CompanyProfileFilter;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import com.motiveschina.erp.domain.common.company.CompanyProfileStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyProfileService {

    private final CompanyProfileRepository companyProfileRepository;

    @Transactional(rollbackFor = Exception.class)
    public CompanyProfile save(CompanyProfileDto dto) {
        var companyProfile = Optional.ofNullable(dto.getId())
            .map(companyProfileRepository::require)
            .orElseGet(CompanyProfile::new);

        companyProfile.setName(dto.getName());
        companyProfile.setNameEn(dto.getNameEn());
        companyProfile.setUnifiedCode(dto.getUnifiedCode());
        companyProfile.setAddress(dto.getAddress());
        companyProfile.setAddressEn(dto.getAddressEn());
        companyProfile.setSigningLocation(dto.getSigningLocation());
        companyProfile.setPhone(dto.getPhone());
        companyProfile.setFax(dto.getFax());
        companyProfile.setContactPerson(dto.getContactPerson());
        companyProfile.setEmail(dto.getEmail());
        companyProfile.setBankName(dto.getBankName());
        companyProfile.setBankAddress(dto.getBankAddress());
        companyProfile.setSwiftCode(dto.getSwiftCode());
        companyProfile.setBankAccount(dto.getBankAccount());

        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyProfile submit(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        companyProfile.submit();
        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyProfile enable(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        companyProfile.enable();
        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyProfile disable(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        companyProfile.disable();
        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        AssertionUtils.must(companyProfile.getStatus() == CompanyProfileStatus.DRAFT, CompanyProfile.INVALID_STATUS);
        companyProfileRepository.delete(companyProfile);
    }

    @Transactional(readOnly = true)
    public Page<CompanyProfile> query(CompanyProfileQuery query, Pageable pageable) {
        var filter = CompanyProfileFilter.builder()
            .name(query.getName())
            .status(query.getStatus())
            .build();
        return companyProfileRepository.query(filter, pageable);
    }
}

