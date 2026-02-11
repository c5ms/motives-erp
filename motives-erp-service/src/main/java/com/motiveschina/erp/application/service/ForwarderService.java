package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.application.model.query.ForwarderQuery;
import com.motiveschina.erp.domain.common.partner.Forwarder;
import com.motiveschina.erp.domain.common.partner.ForwarderFilter;
import com.motiveschina.erp.domain.common.partner.ForwarderRepository;
import com.motiveschina.erp.domain.common.partner.PartnerStatus;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ForwarderService {

    private final ForwarderRepository forwarderRepository;

    @Transactional(rollbackFor = Exception.class)
    public Forwarder save(ForwarderDto dto) {
        var forwarder = Optional.ofNullable(dto.getId())
            .map(forwarderRepository::require)
            .orElseGet(Forwarder::new);

        AssertionUtils.must(forwarderRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), Forwarder.DUPLICATE_NAME);
        AssertionUtils.must(forwarderRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), Forwarder.DUPLICATE_SHORT_NAME);

        forwarder.setName(dto.getName());
        forwarder.setNameEn(dto.getNameEn());
        forwarder.setShortName(dto.getShortName());
        forwarder.setCountry(dto.getCountry());
        forwarder.setRegion(dto.getRegion());
        forwarder.setLegalRepresentative(dto.getLegalRepresentative());
        forwarder.setRegisteredCapital(dto.getRegisteredCapital());
        forwarder.setUnifiedCode(dto.getUnifiedCode());
        forwarder.setAddress(dto.getAddress());
        forwarder.setAddressEn(dto.getAddressEn());
        forwarder.setPhone(dto.getPhone());
        forwarder.setFax(dto.getFax());
        forwarder.setEmail(dto.getEmail());
        forwarder.setContactName(dto.getContactName());
        forwarder.setContactPhone(dto.getContactPhone());
        forwarder.setContactEmail(dto.getContactEmail());
        forwarder.setPaymentTerm(dto.getPaymentTerm());
        forwarder.setPaymentMethod(dto.getPaymentMethod());
        forwarder.setSettlementCurrency(dto.getSettlementCurrency());
        forwarder.setBank(dto.getBank());
        forwarder.setBankAddress(dto.getBankAddress());
        forwarder.setBankAccount(dto.getBankAccount());
        forwarder.setSwiftCode(dto.getSwiftCode());
        forwarder.setRemark(dto.getRemark());

        if (forwarder.isNew()) {
            forwarder.setStatus(PartnerStatus.DRAFT);
        }

        forwarderRepository.save(forwarder);
        return forwarder;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var forwarder = forwarderRepository.require(id);
        AssertionUtils.must(forwarder.getStatus() == PartnerStatus.DRAFT, Forwarder.INVALID_STATUS);
        forwarderRepository.delete(forwarder);
    }

    @Transactional(rollbackFor = Exception.class)
    public Forwarder submit(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.submit();
        forwarderRepository.save(forwarder);
        return forwarder;
    }

    @Transactional(rollbackFor = Exception.class)
    public Forwarder enable(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.enable();
        forwarderRepository.save(forwarder);
        return forwarder;
    }

    @Transactional(rollbackFor = Exception.class)
    public Forwarder disable(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.disable();
        forwarderRepository.save(forwarder);
        return forwarder;
    }

    @Transactional(readOnly = true)
    public Page<Forwarder> query(ForwarderQuery query, Pageable pageable) {
        var filter = ForwarderFilter.builder()
            .name(query.getName())
            .shortName(query.getShortName())
            .status(query.getStatus())
            .build();
        return forwarderRepository.query(filter, pageable);
    }
}
