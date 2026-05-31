package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MenuDto;
import com.motiveschina.erp.application.model.dto.RoleDto;
import com.motiveschina.erp.application.model.dto.UserDto;
import com.motiveschina.erp.application.model.query.RoleQuery;
import com.motiveschina.erp.application.service.RoleService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "角色", description = "角色列表与 CRUD，用于用户管理授权")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "角色列表（供用户授权勾选）")
    @GetMapping("role.list")
    public List<RoleDto> list() {
        return roleService.list();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("role.getById")
    public Optional<RoleDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return roleService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("role.query")
    public PageResult<RoleDto> query(@ParameterObject RoleQuery query,
                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = roleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("role.save")
    public RoleDto save(@Valid @RequestBody RoleDto dto) {
        return roleService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("role.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        roleService.delete(id);
    }

    @Operation(summary = "查询角色下的用户列表")
    @GetMapping("role.listUsersByRole")
    public List<UserDto> listUsersByRole(@Parameter(description = "角色ID") @RequestParam Long roleId) {
        return roleService.listUsersByRole(roleId);
    }

    @Operation(summary = "查询可添加的用户（未授权该角色）")
    @GetMapping("role.listAvailableUsersByRole")
    public List<UserDto> listAvailableUsersByRole(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword) {
        return roleService.listAvailableUsersByRole(roleId, keyword);
    }

    @Operation(summary = "给用户添加角色")
    @PostMapping("role.addUserToRole")
    public void addUserToRole(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @Parameter(description = "用户ID") @RequestParam Long userId) {
        roleService.addUserToRole(roleId, userId);
    }

    @Operation(summary = "移除用户的角色")
    @PostMapping("role.removeUserFromRole")
    public void removeUserFromRole(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @Parameter(description = "用户ID") @RequestParam Long userId) {
        roleService.removeUserFromRole(roleId, userId);
    }

    @Operation(summary = "查询角色授权的菜单列表")
    @GetMapping("role.listMenusByRole")
    public List<MenuDto> listMenusByRole(@Parameter(description = "角色ID") @RequestParam Long roleId) {
        return roleService.listMenusByRole(roleId);
    }

    @Operation(summary = "查询可授权的菜单（未授权给该角色）")
    @GetMapping("role.listAvailableMenusByRole")
    public List<MenuDto> listAvailableMenusByRole(@Parameter(description = "角色ID") @RequestParam Long roleId) {
        return roleService.listAvailableMenusByRole(roleId);
    }

    @Operation(summary = "保存角色菜单授权（全量覆盖）")
    @PostMapping("role.saveRoleMenus")
    public void saveRoleMenus(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @RequestBody List<Long> menuIds) {
        roleService.saveRoleMenus(roleId, menuIds);
    }

    @Operation(summary = "给角色添加菜单")
    @PostMapping("role.addMenuToRole")
    public void addMenuToRole(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @Parameter(description = "菜单ID") @RequestParam Long menuId) {
        roleService.addMenuToRole(roleId, menuId);
    }

    @Operation(summary = "移除角色的菜单")
    @PostMapping("role.removeMenuFromRole")
    public void removeMenuFromRole(
        @Parameter(description = "角色ID") @RequestParam Long roleId,
        @Parameter(description = "菜单ID") @RequestParam Long menuId) {
        roleService.removeMenuFromRole(roleId, menuId);
    }
}
