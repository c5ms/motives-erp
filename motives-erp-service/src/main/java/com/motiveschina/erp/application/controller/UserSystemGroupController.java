package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.UserSystemGroupDto;
import com.motiveschina.erp.application.service.UserSystemGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "用户架构关联管理", description = "用户系统内组织架构关联的管理接口")
@RequiredArgsConstructor
public class UserSystemGroupController {

    private final UserSystemGroupService userSystemGroupService;

    @Operation(summary = "设置用户架构")
    @PostMapping("userSystemGroup.set")
    public UserSystemGroupDto set(@Valid @RequestBody UserSystemGroupDto dto) {
        return userSystemGroupService.set(dto);
    }

    @Operation(summary = "根据用户ID获取")
    @GetMapping("userSystemGroup.getByUserId")
    public Optional<UserSystemGroupDto> getByUserId(@Parameter(description = "用户ID") @RequestParam Long userId) {
        return userSystemGroupService.getByUserId(userId);
    }

    @Operation(summary = "删除用户架构")
    @PostMapping("userSystemGroup.delete")
    public void delete(@Parameter(description = "用户ID") @RequestParam Long userId) {
        userSystemGroupService.delete(userId);
    }
}