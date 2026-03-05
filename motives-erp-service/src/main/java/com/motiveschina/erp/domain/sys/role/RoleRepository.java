package com.motiveschina.erp.domain.sys.role;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.Optional;

public interface RoleRepository extends DomainRepository<Role, Long> {
    Optional<Role> findByIdIsNotAndName(Long id, String name);
}
