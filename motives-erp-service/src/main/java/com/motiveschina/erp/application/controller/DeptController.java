package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.DeptDto;
import com.motiveschina.erp.application.model.dto.DeptUserDto;
import com.motiveschina.erp.application.model.query.AvailableUserQuery;
import com.motiveschina.erp.application.model.query.DeptQuery;
import com.motiveschina.erp.application.service.DeptService;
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

@RestController
@Tag(name = "部门管理", description = "部门的管理接口")
@RequiredArgsConstructor
public class DeptController {

    private final DeptService deptService;

    @Operation(summary = "保存")
    @PostMapping("dept.save")
    public DeptDto save(@Valid @RequestBody DeptDto dto) {
        return deptService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("dept.getById")
    public DeptDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deptService.getById(id).orElse(null);
    }

    @Operation(summary = "删除")
    @PostMapping("dept.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        deptService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("dept.query")
    public PageResult<DeptDto> query(@ParameterObject DeptQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = deptService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取所有部门")
    @GetMapping("dept.list")
    public List<DeptDto> list() {
        return deptService.listAll();
    }

    @Operation(summary = "获取所有活跃部门")
    @GetMapping("dept.listAllActive")
    public List<DeptDto> listAllActive() {
        return deptService.listAllActive();
    }

    @Operation(summary = "查询部门下所有用户")
    @GetMapping("dept.listUsers")
    public List<DeptUserDto> listUsers(@Parameter(description = "部门ID") @RequestParam Long deptId) {
        return deptService.listUsers(deptId);
    }

    @Operation(summary = "查询可添加用户")
    @GetMapping("dept.listAvailableUsers")
    public List<DeptUserDto> listAvailableUsers(@ParameterObject AvailableUserQuery query) {
        return deptService.listAvailableUsers(query);
    }

    @Operation(summary = "添加用户到部门")
    @PostMapping("dept.addUser")
    public void addUser(@Parameter(description = "部门ID") @RequestParam Long deptId,
                        @Parameter(description = "用户ID") @RequestParam Long userId) {
        deptService.addUser(deptId, userId);
    }

    @Operation(summary = "从部门移除用户")
    @PostMapping("dept.removeUser")
    public void removeUser(@Parameter(description = "部门ID") @RequestParam Long deptId,
                          @Parameter(description = "用户ID") @RequestParam Long userId) {
        deptService.removeUser(deptId, userId);
    }

    @Operation(summary = "设置在部门的角色")
    @PostMapping("dept.setUserRoles")
    public void setUserRoles(@Parameter(description = "部门ID") @RequestParam Long deptId,
                              @Parameter(description = "用户ID") @RequestParam Long userId,
                              @Parameter(description = "角色ID列表") @RequestParam List<Long> roleIds) {
        deptService.setUserRoles(deptId, userId, roleIds);
    }

    @Operation(summary = "获取用户在部门的角色")
    @GetMapping("dept.getUserRoles")
    public List<Long> getUserRoles(@Parameter(description = "部门ID") @RequestParam Long deptId,
                                   @Parameter(description = "用户ID") @RequestParam Long userId) {
        return deptService.getUserRoles(deptId, userId);
    }

    @Operation(summary = "设置在部门的采购岗位")
    @PostMapping("dept.setUserPositions")
    public void setUserPositions(@Parameter(description = "部门ID") @RequestParam Long deptId,
                                  @Parameter(description = "用户ID") @RequestParam Long userId,
                                  @Parameter(description = "岗位ID列表") @RequestParam List<Long> positionIds) {
        deptService.setUserPositions(deptId, userId, positionIds);
    }

    @Operation(summary = "获取用户在部门的采购岗位")
    @GetMapping("dept.getUserPositions")
    public List<Long> getUserPositions(@Parameter(description = "部门ID") @RequestParam Long deptId,
                                       @Parameter(description = "用户ID") @RequestParam Long userId) {
        return deptService.getUserPositions(deptId, userId);
    }
}
