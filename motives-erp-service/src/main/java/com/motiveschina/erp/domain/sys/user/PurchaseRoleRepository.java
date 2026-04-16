package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.Optional;

public interface PurchaseRoleRepository extends DomainRepository<PurchaseRole, Long> {

    Optional<PurchaseRole> findByIdIsNotAndCode(Long id, String code);
}
