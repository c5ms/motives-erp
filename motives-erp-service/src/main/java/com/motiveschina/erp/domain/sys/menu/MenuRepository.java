package com.motiveschina.erp.domain.sys.menu;

import com.motiveschina.erp.framework.core.DomainRepository;

import java.util.List;
import java.util.Optional;

/**
 * 菜单仓库接口。
 * 提供菜单实体的持久化操作。
 */
public interface MenuRepository extends DomainRepository<Menu, Long> {

    List<Menu> findByParentId(Long parentId);

    List<Menu> findByParentIdIsNull();

    List<Menu> findAllByStatus(MenuStatus status);

    Optional<Menu> findByIdIsNotAndName(Long id, String name);
}