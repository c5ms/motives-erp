package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.query.CompanyQuery;
import com.motiveschina.erp.application.service.CompanyService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "公司抬头管理", description = "公司抬头的管理接口")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @Operation(summary = "保存")
    @PostMapping("company.save")
    public CompanyDto save(@Valid @RequestBody CompanyDto dto) {
        return companyService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("company.getById")
    public Optional<CompanyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return companyService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("company.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        companyService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("company.submit")
    public CompanyDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return companyService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("company.enable")
    public CompanyDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return companyService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("company.disable")
    public CompanyDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return companyService.disable(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("company.query")
    public PageResult<CompanyDto> query(@ParameterObject CompanyQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = companyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "列表查询")
    @GetMapping("company.list")
    public List<CompanyDto> list(@ParameterObject CompanyQuery query,
                                 @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        return companyService.list(query, sort);
    }
}
