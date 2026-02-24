package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ThirdCompanyConverter;
import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdCompanyQuery;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
import com.motiveschina.erp.domain.sys.partner.ThirdCompany;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ThirdCompanyService {

    private final ThirdCompanyRepository thirdCompanyRepository;
    private final ThirdCompanyConverter thirdCompanyConverter;

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompanyDto save(ThirdCompanyDto dto) {
        var thirdCompany = Optional.ofNullable(dto.getId())
            .map(thirdCompanyRepository::require)
            .orElseGet(ThirdCompany::new);

        AssertionUtils.must(thirdCompanyRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "三方公司名称已存在");
        AssertionUtils.must(thirdCompanyRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "三方公司简称已存在");

        thirdCompany.setName(dto.getName());
        thirdCompany.setNameEn(dto.getNameEn());
        thirdCompany.setShortName(dto.getShortName());
        thirdCompany.setCountry(dto.getCountry());
        thirdCompany.setRegion(dto.getRegion());
        thirdCompany.setLegalRepresentative(dto.getLegalRepresentative());
        thirdCompany.setUnifiedCode(dto.getUnifiedCode());
        thirdCompany.setAddress(dto.getAddress());
        thirdCompany.setAddressEn(dto.getAddressEn());
        thirdCompany.setPhone(dto.getPhone());
        thirdCompany.setFax(dto.getFax());
        thirdCompany.setEmail(dto.getEmail());
        thirdCompany.setContactName(dto.getContactName());
        thirdCompany.setContactPhone(dto.getContactPhone());
        thirdCompany.setContactEmail(dto.getContactEmail());
        thirdCompany.setPaymentTerm(dto.getPaymentTerm());
        thirdCompany.setPaymentMethod(dto.getPaymentMethod());
        thirdCompany.setSettlementCurrency(dto.getSettlementCurrency());
        thirdCompany.setBank(dto.getBank());
        thirdCompany.setBankAddress(dto.getBankAddress());
        thirdCompany.setBankAccount(dto.getBankAccount());
        thirdCompany.setSwiftCode(dto.getSwiftCode());
        thirdCompany.setRemark(dto.getRemark());

        if (thirdCompany.isNew()) {
            thirdCompany.setStatus(PartnerStatus.DRAFT);
        }

        thirdCompanyRepository.save(thirdCompany);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        AssertionUtils.must(thirdCompany.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        thirdCompanyRepository.delete(thirdCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompanyDto submit(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.submit();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompanyDto enable(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.enable();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Transactional(rollbackFor = Exception.class)
    public ThirdCompanyDto disable(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        thirdCompany.disable();
        thirdCompanyRepository.save(thirdCompany);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Transactional(readOnly = true)
    public Optional<ThirdCompanyDto> getById(Long id) {
        return thirdCompanyRepository.findById(id).map(thirdCompanyConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ThirdCompanyDto> query(ThirdCompanyQuery query, Pageable pageable) {
        var spec = Specifications.query(ThirdCompany.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(ThirdCompany.Fields.name), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get(ThirdCompany.Fields.shortName), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(ThirdCompany.Fields.status), query.getStatus()))
            .getSpec();
        return thirdCompanyRepository.findAll(spec, pageable).map(thirdCompanyConverter::toDto);
    }
}
