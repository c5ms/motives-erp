package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SystemGroupDto;
import com.motiveschina.erp.application.model.query.SystemGroupQuery;
import com.motiveschina.erp.application.service.SystemGroupService;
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

@RestController
@Tag(name = "系统内组织架构管理", description = "系统内组织架构的管理接口")
@RequiredArgsConstructor
public class SystemGroupController {

    private final SystemGroupService systemGroupService;

    @Operation(summary = "保存")
    @PostMapping("systemGroup.save")
    public SystemGroupDto save(@Valid @RequestBody SystemGroupDto dto) {
        return systemGroupService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("systemGroup.getById")
    public SystemGroupDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return systemGroupService.getById(id).orElse(null);
    }

    @Operation(summary = "删除")
    @PostMapping("systemGroup.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        systemGroupService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("systemGroup.query")
    public PageResult<SystemGroupDto> query(@ParameterObject SystemGroupQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = systemGroupService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取所有活跃系统组织架构")
    @GetMapping("systemGroup.listAllActive")
    public java.util.List<SystemGroupDto> listAllActive() {
        return systemGroupService.listAllActive();
    }
}
