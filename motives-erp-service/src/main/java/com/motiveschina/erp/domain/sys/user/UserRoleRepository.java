package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 用户-角色授权仓库接口。
 * 提供用户角色关联的持久化操作，支持按部门维度查询。
 */
public interface UserRoleRepository extends DomainRepository<UserRole, Long> {

    List<UserRole> findByUserId(Long userId);

    List<UserRole> findByRoleId(Long roleId);

    Optional<UserRole> findByRoleIdAndUserId(Long roleId, Long userId);

    List<UserRole> findByUserIdAndDeptId(Long userId, Long deptId);

    List<UserRole> findByDeptId(Long deptId);

    void deleteByUserIdAndDeptId(Long userId, Long deptId);

    void deleteByUserId(Long userId);

    void deleteByRoleId(Long roleId);
}
