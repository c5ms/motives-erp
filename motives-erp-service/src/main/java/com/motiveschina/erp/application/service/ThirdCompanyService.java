package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdCompanyQuery;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.domain.common.partner.ThirdCompany;
import com.motiveschina.erp.domain.common.partner.ThirdCompanyFilter;
import com.motiveschina.erp.domain.common.partner.ThirdCompanyRepository;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return thirdCompany;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var thirdCompany = thirdCompanyRepository.require(id);
        AssertionUtils.must(thirdCompany.getStatus() == PartnerStatus.DRAFT, ThirdCompany.INVALID_STATUS);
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
