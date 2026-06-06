package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.CollaboratorAccountConverter;
import com.motiveschina.erp.application.model.dto.CollaboratorAccountDto;
import com.motiveschina.erp.application.model.query.CollaboratorAccountQuery;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccount;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountRepository;
import com.motiveschina.erp.domain.sys.collaborator.CollaboratorAccountStatus;
import com.motiveschina.erp.domain.core.model.PartnerType;
import com.motiveschina.erp.domain.sys.partner.FactoryRepository;
import com.motiveschina.erp.domain.sys.partner.SupplierRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CollaboratorAccountService {

    private final CollaboratorAccountRepository collaboratorAccountRepository;
    private final FactoryRepository factoryRepository;
    private final SupplierRepository supplierRepository;
    private final CollaboratorAccountConverter collaboratorAccountConverter;
    private final PasswordEncoder passwordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public CollaboratorAccountDto save(CollaboratorAccountDto dto) {
        AssertionUtils.must(collaboratorAccountRepository.findByPartnerIdAndPartnerType(dto.getPartnerId(), dto.getPartnerType()).isEmpty(), "该合作方已有协同账号");
        AssertionUtils.must(collaboratorAccountRepository.findByUsername(dto.getUsername()).isEmpty(), "用户名已存在");

        validatePartner(dto.getPartnerId(), dto.getPartnerType());

        CollaboratorAccount account = new CollaboratorAccount();
        account.setPartnerId(dto.getPartnerId());
        account.setPartnerType(dto.getPartnerType());
        account.setUsername(dto.getUsername());
        account.setPassword(passwordEncoder.encode(dto.getPassword()));
        account.setStatus(CollaboratorAccountStatus.ENABLED);

        collaboratorAccountRepository.save(account);
        return collaboratorAccountConverter.toDto(account);
    }

    @Transactional(rollbackFor = Exception.class)
    public CollaboratorAccountDto enable(Long id) {
        CollaboratorAccount account = collaboratorAccountRepository.require(id);
        account.enable();
        collaboratorAccountRepository.save(account);
        return collaboratorAccountConverter.toDto(account);
    }

    @Transactional(rollbackFor = Exception.class)
    public CollaboratorAccountDto disable(Long id) {
        CollaboratorAccount account = collaboratorAccountRepository.require(id);
        account.disable();
        collaboratorAccountRepository.save(account);
        return collaboratorAccountConverter.toDto(account);
    }

    @Transactional(rollbackFor = Exception.class)
    public CollaboratorAccountDto resetPassword(Long id, String newPassword) {
        CollaboratorAccount account = collaboratorAccountRepository.require(id);
        account.setPassword(passwordEncoder.encode(newPassword));
        collaboratorAccountRepository.save(account);
        return collaboratorAccountConverter.toDto(account);
    }

    @Transactional(readOnly = true)
    public Optional<CollaboratorAccountDto> getById(Long id) {
        return collaboratorAccountRepository.findById(id).map(collaboratorAccountConverter::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<CollaboratorAccountDto> getByPartner(Long partnerId, PartnerType partnerType) {
        return collaboratorAccountRepository.findByPartnerIdAndPartnerType(partnerId, partnerType).map(collaboratorAccountConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<CollaboratorAccountDto> listByPartnerIds(PartnerType partnerType, List<Long> partnerIds) {
        return collaboratorAccountRepository.findByPartnerTypeAndPartnerIdIn(partnerType, partnerIds)
            .stream()
            .map(collaboratorAccountConverter::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Page<CollaboratorAccountDto> query(CollaboratorAccountQuery query, Pageable pageable) {
        return collaboratorAccountRepository.findAll(buildSpec(query), pageable).map(collaboratorAccountConverter::toDto);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CollaboratorAccount account = collaboratorAccountRepository.require(id);
        collaboratorAccountRepository.delete(account);
    }

    private void validatePartner(Long partnerId, PartnerType partnerType) {
        if (partnerType == PartnerType.FACTORY) {
            factoryRepository.require(partnerId, "工厂不存在");
        } else if (partnerType == PartnerType.SUPPLIER) {
            supplierRepository.require(partnerId, "供应商不存在");
        }
    }

    private org.springframework.data.jpa.domain.Specification<CollaboratorAccount> buildSpec(CollaboratorAccountQuery query) {
        return Specifications.query(CollaboratorAccount.class)
            .and(Objects.nonNull(query.getPartnerId()), (root, q, b) -> b.equal(root.get("partnerId"), query.getPartnerId()))
            .and(Objects.nonNull(query.getPartnerType()), (root, q, b) -> b.equal(root.get("partnerType"), query.getPartnerType()))
            .and(StringUtils.isNotBlank(query.getUsername()), (root, q, b) -> b.like(root.get("username"), "%" + query.getUsername() + "%"))
            .and(Objects.nonNull(query.getStatus()), (root, q, b) -> b.equal(root.get("status"), query.getStatus()))
            .getSpec();
    }
}
