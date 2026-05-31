package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.GroupDto;
import com.motiveschina.erp.application.model.dto.GroupUserDto;
import com.motiveschina.erp.application.model.query.AvailableUserQuery;
import com.motiveschina.erp.application.model.query.GroupQuery;
import com.motiveschina.erp.application.service.GroupService;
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
@Tag(name = "组管理", description = "组的管理接口")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @Operation(summary = "保存")
    @PostMapping("group.save")
    public GroupDto save(@Valid @RequestBody GroupDto dto) {
        return groupService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("group.getById")
    public GroupDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return groupService.getById(id).orElse(null);
    }

    @Operation(summary = "删除")
    @PostMapping("group.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        groupService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("group.query")
    public PageResult<GroupDto> query(@ParameterObject GroupQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = groupService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取所有活跃组")
    @GetMapping("group.listAllActive")
    public List<GroupDto> listAllActive() {
        return groupService.listAllActive();
    }

    @Operation(summary = "查询组下所有用户")
    @GetMapping("group.listUsers")
    public List<GroupUserDto> listUsers(@Parameter(description = "组ID") @RequestParam Long groupId) {
        return groupService.listUsers(groupId);
    }

    @Operation(summary = "查询可添加用户")
    @GetMapping("group.listAvailableUsers")
    public List<GroupUserDto> listAvailableUsers(@ParameterObject AvailableUserQuery query) {
        return groupService.listAvailableUsers(query);
    }

    @Operation(summary = "添加用户到组")
    @PostMapping("group.addUser")
    public void addUser(@Parameter(description = "组ID") @RequestParam Long groupId,
                        @Parameter(description = "用户ID") @RequestParam Long userId) {
        groupService.addUser(groupId, userId);
    }

    @Operation(summary = "从组移除用户")
    @PostMapping("group.removeUser")
    public void removeUser(@Parameter(description = "组ID") @RequestParam Long groupId,
                          @Parameter(description = "用户ID") @RequestParam Long userId) {
        groupService.removeUser(groupId, userId);
    }
}