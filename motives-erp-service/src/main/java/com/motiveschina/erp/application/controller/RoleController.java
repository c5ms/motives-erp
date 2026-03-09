package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.RoleDto;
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
}
