package com.motiveschina.erp.domain.sys.user;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 角色-菜单授权仓库接口。
 * 提供角色菜单关联的持久化操作。
 */
public interface RoleMenuRepository extends DomainRepository<RoleMenu, Long> {

    List<RoleMenu> findByRoleId(Long roleId);

    List<RoleMenu> findByRoleIdIn(List<Long> roleIds);

    List<RoleMenu> findByMenuId(Long menuId);

    Optional<RoleMenu> findByRoleIdAndMenuId(Long roleId, Long menuId);

    void deleteByRoleId(Long roleId);

    void deleteByMenuId(Long menuId);
}