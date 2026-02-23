package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ClauseDto;
import com.motiveschina.erp.application.model.query.ClauseQuery;
import com.motiveschina.erp.application.service.ClauseService;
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

import java.util.Optional;

@RestController
@Tag(name = "条款管理", description = "条款的管理接口")
@RequiredArgsConstructor
public class ClauseController {

    private final ClauseService clauseService;

    @Operation(summary = "保存")
    @PostMapping("clause.save")
    public ClauseDto save(@Valid @RequestBody ClauseDto dto) {
        return clauseService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("clause.getById")
    public Optional<ClauseDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return clauseService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("clause.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        clauseService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("clause.submit")
    public ClauseDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return clauseService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("clause.enable")
    public ClauseDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return clauseService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("clause.disable")
    public ClauseDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return clauseService.disable(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("clause.query")
    public PageResult<ClauseDto> query(@ParameterObject ClauseQuery query,
                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = clauseService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
