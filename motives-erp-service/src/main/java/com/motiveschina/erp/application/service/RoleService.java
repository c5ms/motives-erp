package com.motiveschina.erp.application.service;

import com.motiveschina.erp.application.converter.RoleConverter;
import com.motiveschina.erp.application.model.dto.RoleDto;
import com.motiveschina.erp.application.model.query.RoleQuery;
import com.motiveschina.erp.domain.sys.user.permission.Role;
import com.motiveschina.erp.domain.sys.user.permission.RoleRepository;
import com.motiveschina.erp.domain.sys.user.permission.UserRoleRepository;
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

/**
 * 功能角色服务。
 * 提供角色的 CRUD 操作，包括创建、查询、更新、删除。
 */
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleConverter roleConverter;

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
}