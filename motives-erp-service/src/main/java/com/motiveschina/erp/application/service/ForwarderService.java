package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.ForwarderConverter;
import com.motiveschina.erp.application.model.dto.ForwarderDto;
import com.motiveschina.erp.application.model.query.ForwarderQuery;
import com.motiveschina.erp.domain.sys.partner.Forwarder;
import com.motiveschina.erp.domain.sys.partner.ForwarderRepository;
import com.motiveschina.erp.domain.sys.partner.PartnerStatus;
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
public class ForwarderService {

    private final ForwarderRepository forwarderRepository;
    private final ForwarderConverter forwarderConverter;

    @Transactional(rollbackFor = Exception.class)
    public ForwarderDto save(ForwarderDto dto) {
        var forwarder = Optional.ofNullable(dto.getId())
            .map(forwarderRepository::require)
            .orElseGet(Forwarder::new);

        AssertionUtils.must(forwarderRepository.findByIdNotEqualAndName(dto.getId(), dto.getName()).isEmpty(), "货代公司名称已存在");
        AssertionUtils.must(forwarderRepository.findByIdNotEqualAndShortName(dto.getId(), dto.getShortName()).isEmpty(), "货代公司简称已存在");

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
        return forwarderConverter.toDto(forwarder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        var forwarder = forwarderRepository.require(id);
        AssertionUtils.must(forwarder.getStatus() == PartnerStatus.DRAFT, "只有草稿状态可删除");
        forwarderRepository.delete(forwarder);
    }

    @Transactional(rollbackFor = Exception.class)
    public ForwarderDto submit(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.submit();
        forwarderRepository.save(forwarder);
        return forwarderConverter.toDto(forwarder);
    }

    @Transactional(rollbackFor = Exception.class)
    public ForwarderDto enable(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.enable();
        forwarderRepository.save(forwarder);
        return forwarderConverter.toDto(forwarder);
    }

    @Transactional(rollbackFor = Exception.class)
    public ForwarderDto disable(Long id) {
        var forwarder = forwarderRepository.require(id);
        forwarder.disable();
        forwarderRepository.save(forwarder);
        return forwarderConverter.toDto(forwarder);
    }

    @Transactional(readOnly = true)
    public Optional<ForwarderDto> getById(Long id) {
        return forwarderRepository.findById(id).map(forwarderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ForwarderDto> query(ForwarderQuery query, Pageable pageable) {
        var spec = Specifications.query(Forwarder.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(Forwarder.Fields.name), "%" + query.getName() + "%"))
            .and(StringUtils.isNotBlank(query.getShortName()), (root, q, b) -> b.like(root.get(Forwarder.Fields.shortName), "%" + query.getShortName() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get(Forwarder.Fields.status), query.getStatus()))
            .and(StringUtils.isNotBlank(query.getCountry()), (root, q, b) -> b.like(root.get("country"), "%" + query.getCountry().trim() + "%"))
            .getSpec();
        return forwarderRepository.findAll(spec, pageable).map(forwarderConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ForwarderDto> search(String keyword, Pageable pageable) {
        var spec = Specifications.query(Forwarder.class)
            .and((root, q, b) -> b.or(
                b.like(root.get(Forwarder.Fields.name), "%" + keyword + "%"),
                b.like(root.get(Forwarder.Fields.shortName), "%" + keyword + "%")
            ));
        return forwarderRepository.findAll(spec.getSpec(), pageable).map(forwarderConverter::toDto);
    }
}
