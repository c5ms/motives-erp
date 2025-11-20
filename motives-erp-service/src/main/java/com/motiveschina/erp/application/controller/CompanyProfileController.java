package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.CompanyProfileConverter;
import com.motiveschina.erp.application.model.dto.CompanyProfileDto;
import com.motiveschina.erp.application.model.query.CompanyProfileQuery;
import com.motiveschina.erp.application.service.CompanyProfileService;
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
public class CompanyProfileController {

    private final CompanyProfileService companyProfileService;
    private final CompanyProfileConverter companyProfileConverter;

    @Operation(summary = "保存")
    @PostMapping("companyProfile.save")
    public CompanyProfileDto save(@Valid @RequestBody CompanyProfileDto dto) {
        var companyProfile = companyProfileService.save(dto);
        return companyProfileConverter.toDto(companyProfile);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("companyProfile.getById")
    public Optional<CompanyProfileDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return companyProfileConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("companyProfile.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        companyProfileService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("companyProfile.submit")
    public CompanyProfileDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var companyProfile = companyProfileService.submit(id);
        return companyProfileConverter.toDto(companyProfile);
    }

    @Operation(summary = "启用")
    @PostMapping("companyProfile.enable")
    public CompanyProfileDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var companyProfile = companyProfileService.enable(id);
        return companyProfileConverter.toDto(companyProfile);
    }

    @Operation(summary = "禁用")
    @PostMapping("companyProfile.disable")
    public CompanyProfileDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var companyProfile = companyProfileService.disable(id);
        return companyProfileConverter.toDto(companyProfile);
    }

    @Operation(summary = "分页查询")
    @GetMapping("companyProfile.query")
    public PageResult<CompanyProfileDto> query(@ParameterObject CompanyProfileQuery query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = companyProfileService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(companyProfileConverter::toDto);
    }
}

