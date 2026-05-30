package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.DeptDto;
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

    @Operation(summary = "获取所有活跃部门")
    @GetMapping("dept.listAllActive")
    public java.util.List<DeptDto> listAllActive() {
        return deptService.listAllActive();
    }
}