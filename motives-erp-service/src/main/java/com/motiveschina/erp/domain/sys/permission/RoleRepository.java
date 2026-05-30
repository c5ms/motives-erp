package com.motiveschina.erp.domain.sys.user.permission;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.Optional;

/**
 * 功能角色仓库接口。
 * 提供角色实体的持久化操作。
 */
public interface RoleRepository extends DomainRepository<Role, Long> {

    Optional<Role> findByIdIsNotAndName(Long id, String name);
}