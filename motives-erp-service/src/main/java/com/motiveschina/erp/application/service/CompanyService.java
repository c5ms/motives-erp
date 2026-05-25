package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.CompanyConverter;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.query.CompanyQuery;
import com.motiveschina.erp.domain.sys.company.Company;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
import com.motiveschina.erp.domain.sys.company.CompanyStatus;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyConverter companyConverter;

    @Transactional(rollbackFor = Exception.class)
    public CompanyDto save(CompanyDto dto) {
        var company = Optional.ofNullable(dto.getId())
            .map(companyRepository::require)
            .orElseGet(Company::new);

        company.setName(dto.getName());
        company.setShortName(dto.getShortName());
        company.setNameEn(dto.getNameEn());
        company.setUnifiedCode(dto.getUnifiedCode());
        company.setAddress(dto.getAddress());
        company.setAddressEn(dto.getAddressEn());
        company.setSigningLocation(dto.getSigningLocation());
        company.setPhone(dto.getPhone());
        company.setFax(dto.getFax());
        company.setContactPerson(dto.getContactPerson());
        company.setEmail(dto.getEmail());
        company.setBankName(dto.getBankName());
        company.setBankAddress(dto.getBankAddress());
        company.setSwiftCode(dto.getSwiftCode());
        company.setBankAccount(dto.getBankAccount());
        company.setRegion(dto.getRegion());
        company.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);

        if (Boolean.TRUE.equals(dto.getIsTariffBearer())) {
            var existing = companyRepository.findAllByStatus(CompanyStatus.ENABLED).stream()
                .filter(Company::isTariffBearer)
                .findFirst();
            AssertionUtils.must(existing.isEmpty() || existing.get().getId().equals(dto.getId()),
                "已有其他往来账户配置为关税承担方，只能配置一个");
            company.setTariffBearer(true);
        } else {
            company.setTariffBearer(false);
        }

        if (Boolean.TRUE.equals(dto.getIsCommissionBearer())) {
            var existing = companyRepository.findAllByStatus(CompanyStatus.ENABLED).stream()
                .filter(Company::isCommissionBearer)
                .findFirst();
            AssertionUtils.must(existing.isEmpty() || existing.get().getId().equals(dto.getId()),
                "已有其他往来账户配置为佣金承担方，只能配置一个");
            company.setCommissionBearer(true);
        } else {
            company.setCommissionBearer(false);
        }

        companyRepository.save(company);
        return companyConverter.toDto(company);
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyDto submit(Long id) {
        var company = companyRepository.require(id);
        company.submit();
        companyRepository.save(company);
        return companyConverter.toDto(company);
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyDto enable(Long id) {
        var company = companyRepository.require(id);
        company.enable();
        companyRepository.save(company);
        return companyConverter.toDto(company);
    }

    @Transactional(rollbackFor = Exception.class)
    public CompanyDto disable(Long id) {
        var company = companyRepository.require(id);
        company.disable();
        companyRepository.save(company);
        return companyConverter.toDto(company);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var company = companyRepository.require(id);
        AssertionUtils.must(company.getStatus() == CompanyStatus.DRAFT, "只有草稿状态可删除");
        companyRepository.delete(company);
    }

    @Transactional(readOnly = true)
    public Optional<CompanyDto> getById(Long id) {
        return companyRepository.findById(id).map(companyConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<CompanyDto> query(CompanyQuery query, Pageable pageable) {
        return companyRepository.findAll(buildCompanySpec(query), pageable).map(companyConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<CompanyDto> list(CompanyQuery query, Sort sort) {
        return companyRepository.findAll(buildCompanySpec(query), sort).stream()
            .map(companyConverter::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<Company> buildCompanySpec(CompanyQuery query) {
        return Specifications.query(Company.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getUnifiedCode()), (root, q, b) -> b.like(root.get("unifiedCode"), "%" + query.getUnifiedCode() + "%"))
            .getSpec();
    }
}
