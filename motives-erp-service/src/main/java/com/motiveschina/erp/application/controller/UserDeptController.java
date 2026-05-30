package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.UserDeptDto;
import com.motiveschina.erp.application.service.UserDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "用户部门关联管理", description = "用户部门关联的管理接口")
@RequiredArgsConstructor
public class UserDeptController {

    private final UserDeptService userDeptService;

    @Operation(summary = "设置用户部门（批量授权）")
    @PostMapping("userDept.set")
    public UserDeptDto set(@Valid @RequestBody UserDeptDto dto) {
        return userDeptService.set(dto);
    }

    @Operation(summary = "根据用户ID获取")
    @GetMapping("userDept.getByUserId")
    public UserDeptDto getByUserId(@Parameter(description = "用户ID") @RequestParam Long userId) {
        return userDeptService.getByUserId(userId);
    }

    @Operation(summary = "删除用户部门授权")
    @PostMapping("userDept.delete")
    public void delete(@Parameter(description = "用户ID") @RequestParam Long userId) {
        userDeptService.delete(userId);
    }
}