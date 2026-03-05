package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.Optional;

public interface RoleRepository extends DomainRepository<Role, Long> {
    Optional<Role> findByIdIsNotAndName(Long id, String name);
}
