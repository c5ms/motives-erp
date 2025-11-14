package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.CompanyProfileDto;
import com.motiveschina.erp.application.model.query.CompanyProfileQuery;
import com.motiveschina.erp.domain.common.company.CompanyProfile;
import com.motiveschina.erp.domain.common.company.CompanyProfileFilter;
import com.motiveschina.erp.domain.common.company.CompanyProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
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

        companyProfile.setNameCn(dto.getNameCn());
        companyProfile.setNameEn(dto.getNameEn());
        companyProfile.setUnifiedCode(dto.getUnifiedCode());
        companyProfile.setAddressCn(dto.getAddressCn());
        companyProfile.setAddressEn(dto.getAddressEn());
        companyProfile.setSigningLocation(dto.getSigningLocation());
        companyProfile.setPhone(dto.getPhone());
        companyProfile.setFax(dto.getFax());
        companyProfile.setContactPerson(dto.getContactPerson());
        companyProfile.setWebsite(dto.getWebsite());
        companyProfile.setEmail(dto.getEmail());
        companyProfile.setBankName(dto.getBankName());
        companyProfile.setBankAddress(dto.getBankAddress());
        companyProfile.setSwiftCode(dto.getSwiftCode());
        companyProfile.setBankAccount(dto.getBankAccount());
        companyProfile.setIsDefault(dto.getIsDefault());

        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            companyProfileRepository.findAll()
                .stream().filter(profile -> !Objects.equals(profile.getId(), companyProfile.getId()))
                .peek(CompanyProfile::asNotDefault)
                .forEach(companyProfileRepository::save);
        }

        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        companyProfileRepository.delete(companyProfile);
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyProfile setAsDefault(Long id) {
        var companyProfile = companyProfileRepository.require(id);
        companyProfileRepository.findAll()
            .stream().filter(profile -> !Objects.equals(profile.getId(), id))
            .peek(CompanyProfile::asNotDefault)
            .forEach(companyProfileRepository::save);
        companyProfile.setIsDefault(true);
        companyProfileRepository.save(companyProfile);
        return companyProfile;
    }

    @Transactional(readOnly = true)
    public Page<CompanyProfile> query(CompanyProfileQuery query, Pageable pageable) {
        var filter = CompanyProfileFilter.builder()
            .nameCn(query.getNameCn())
            .isDefault(query.getIsDefault())
            .build();
        return companyProfileRepository.query(filter, pageable);
    }
}

