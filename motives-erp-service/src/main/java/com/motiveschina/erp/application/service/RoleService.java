package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.RoleConverter;
import com.motiveschina.erp.application.converter.UserConvertor;
import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.application.model.dto.RoleDto;
import com.motiveschina.erp.application.model.dto.UserDto;
import com.motiveschina.erp.application.model.query.RoleQuery;
import com.motiveschina.erp.application.model.query.UserQuery;
import com.motiveschina.erp.domain.sys.menu.Menu;
import com.motiveschina.erp.domain.sys.menu.MenuRepository;
import com.motiveschina.erp.domain.sys.menu.MenuStatus;
import com.motiveschina.erp.domain.sys.user.Role;
import com.motiveschina.erp.domain.sys.user.RoleMenu;
import com.motiveschina.erp.domain.sys.user.RoleMenuRepository;
import com.motiveschina.erp.domain.sys.user.RoleRepository;
import com.motiveschina.erp.domain.sys.user.User;
import com.motiveschina.erp.domain.sys.user.UserRepository;
import com.motiveschina.erp.domain.sys.user.UserRole;
import com.motiveschina.erp.domain.sys.user.UserRoleRepository;
import com.motiveschina.erp.framework.core.Specifications;
import com.motiveschina.erp.framework.utils.AssertionUtils;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 功能角色服务。
 * 提供角色的 CRUD 操作，包括创建、查询、更新、删除。
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleMenuRepository roleMenuRepository;
    private final UserRepository userRepository;
    private final MenuRepository menuRepository;
    private final RoleConverter roleConverter;
    private final UserConvertor userConvertor;

    @Transactional(rollbackFor = Exception.class)
    public RoleDto save(RoleDto dto) {
        var r = Optional.ofNullable(dto.getId()).map(roleRepository::require).orElseGet(Role::new);
        AssertionUtils.must(roleRepository.findByIdIsNotAndName(dto.getId(), dto.getName()).isEmpty(), "角色名称已存在");
        r.setName(dto.getName());
        r.setPermissions(dto.getPermissions() == null ? List.of() : new ArrayList<>(dto.getPermissions()));
        return roleConverter.toDto(roleRepository.save(r));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        userRoleRepository.deleteByRoleId(id);
        roleMenuRepository.deleteByRoleId(id);
        roleRepository.delete(roleRepository.require(id));
    }

    public Optional<RoleDto> getById(Long id) {
        return roleRepository.findById(id).map(roleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<RoleDto> list() {
        return roleRepository.findAll().stream().map(roleConverter::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Page<RoleDto> query(RoleQuery query, Pageable pageable) {
        var spec = Specifications.query(Role.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get(Role.Fields.name), "%" + query.getName() + "%"))
            .getSpec();
        return roleRepository.findAll(spec, pageable).map(roleConverter::toDto);
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsersByRole(Long roleId) {
        roleRepository.require(roleId);
        var userRoles = userRoleRepository.findByRoleId(roleId);
        var userIds = userRoles.stream().map(UserRole::getUserId).toList();
        return userRepository.findAllById(userIds).stream().map(userConvertor::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<UserDto> listAvailableUsersByRole(Long roleId, String keyword) {
        roleRepository.require(roleId);
        var existingUserIds = userRoleRepository.findByRoleId(roleId)
            .stream().map(UserRole::getUserId).collect(Collectors.toSet());
        var query = new UserQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query.setName(keyword);
        }
        query.setActive(true);
        return userRepository.findAll(buildUserSearchSpec(query))
            .stream()
            .filter(u -> !existingUserIds.contains(u.getId()))
            .map(userConvertor::toDto)
            .toList();
    }

    private org.springframework.data.jpa.domain.Specification<User> buildUserSearchSpec(UserQuery query) {
        return Specifications.query(User.class)
            .and(StringUtils.isNotBlank(query.getName()), (root, q, b) -> b.like(root.get("name"), "%" + query.getName() + "%"))
            .and(query.getActive() != null, (root, q, b) -> b.equal(root.get("active"), query.getActive()))
            .getSpec();
    }

    @Transactional(rollbackFor = Exception.class)
    public void addUserToRole(Long roleId, Long userId) {
        roleRepository.require(roleId);
        userRepository.require(userId);
        AssertionUtils.must(userRoleRepository.findByRoleIdAndUserId(roleId, userId).isEmpty(), "用户已拥有该角色");
        var ur = new UserRole();
        ur.setRoleId(roleId);
        ur.setUserId(userId);
        userRoleRepository.save(ur);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeUserFromRole(Long roleId, Long userId) {
        roleRepository.require(roleId);
        userRepository.require(userId);
        var ur = userRoleRepository.findByRoleIdAndUserId(roleId, userId)
            .orElseThrow(() -> new IllegalArgumentException("用户未拥有该角色"));
        userRoleRepository.delete(ur);
    }

    @Transactional(readOnly = true)
    public List<MenuDto> listMenusByRole(Long roleId) {
        roleRepository.require(roleId);
        var roleMenus = roleMenuRepository.findByRoleId(roleId);
        var menuIds = roleMenus.stream().map(RoleMenu::getMenuId).toList();
        return menuRepository.findAllById(menuIds)
            .stream()
            .map(this::toMenuDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuDto> listAvailableMenusByRole(Long roleId) {
        roleRepository.require(roleId);
        var existingMenuIds = roleMenuRepository.findByRoleId(roleId)
            .stream().map(RoleMenu::getMenuId).collect(Collectors.toSet());
        return menuRepository.findAllByStatus(MenuStatus.ACTIVE)
            .stream()
            .filter(m -> !existingMenuIds.contains(m.getId()))
            .map(this::toMenuDto)
            .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        roleRepository.require(roleId);
        roleMenuRepository.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            var validMenus = menuRepository.findAllById(menuIds);
            for (Menu menu : validMenus) {
                var rm = new RoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menu.getId());
                roleMenuRepository.save(rm);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void addMenuToRole(Long roleId, Long menuId) {
        roleRepository.require(roleId);
        menuRepository.require(menuId);
        AssertionUtils.must(roleMenuRepository.findByRoleIdAndMenuId(roleId, menuId).isEmpty(), "角色已拥有该菜单");
        var rm = new RoleMenu();
        rm.setRoleId(roleId);
        rm.setMenuId(menuId);
        roleMenuRepository.save(rm);
    }

    @Transactional(rollbackFor = Exception.class)
    public void removeMenuFromRole(Long roleId, Long menuId) {
        roleRepository.require(roleId);
        menuRepository.require(menuId);
        var rm = roleMenuRepository.findByRoleIdAndMenuId(roleId, menuId)
            .orElseThrow(() -> new IllegalArgumentException("角色未拥有该菜单"));
        roleMenuRepository.delete(rm);
    }

    private MenuDto toMenuDto(Menu menu) {
        var dto = new MenuDto();
        dto.setId(menu.getId());
        dto.setParentId(menu.getParentId());
        dto.setName(menu.getName());
        dto.setPath(menu.getPath());
        dto.setComponent(menu.getComponent());
        dto.setSortOrder(menu.getSortOrder());
        dto.setType(menu.getType());
        dto.setPerms(menu.getPerms());
        dto.setStatus(menu.getStatus());
        dto.setRemark(menu.getRemark());
        return dto;
    }
}
