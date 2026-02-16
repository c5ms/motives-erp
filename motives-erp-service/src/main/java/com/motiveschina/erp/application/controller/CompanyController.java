package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CompanyConverter;
import com.motiveschina.erp.application.model.dto.CompanyDto;
import com.motiveschina.erp.application.model.query.CompanyQuery;
import com.motiveschina.erp.application.service.CompanyService;
import com.motiveschina.erp.domain.sys.company.CompanyRepository;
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
@Tag(name = "公司抬头管理", description = "公司抬头的管理接口")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyConverter companyConverter;
    private final CompanyRepository companyRepository;

    @Operation(summary = "保存")
    @PostMapping("company.save")
    public CompanyDto save(@Valid @RequestBody CompanyDto dto) {
        var company = companyService.save(dto);
        return companyConverter.toDto(company);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("company.getById")
    public Optional<CompanyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return companyRepository.findById(id).map(companyConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("company.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        companyService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("company.submit")
    public CompanyDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var company = companyService.submit(id);
        return companyConverter.toDto(company);
    }

    @Operation(summary = "启用")
    @PostMapping("company.enable")
    public CompanyDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var company = companyService.enable(id);
        return companyConverter.toDto(company);
    }

    @Operation(summary = "禁用")
    @PostMapping("company.disable")
    public CompanyDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var company = companyService.disable(id);
        return companyConverter.toDto(company);
    }

    @Operation(summary = "分页查询")
    @GetMapping("company.query")
    public PageResult<CompanyDto> query(@ParameterObject CompanyQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = companyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(companyConverter::toDto);
    }
}
