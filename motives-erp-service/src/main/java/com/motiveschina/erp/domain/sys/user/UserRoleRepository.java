package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 用户-角色授权仓库接口。
 * 提供用户角色关联的持久化操作，包括按用户ID查询角色、按角色ID查询用户等。
 */
public interface UserRoleRepository extends DomainRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    List<UserRole> findByRoleId(Long roleId);

    Optional<UserRole> findByRoleIdAndUserId(Long roleId, Long userId);

    void deleteByUserId(Long userId);

    void deleteByRoleId(Long roleId);
}
