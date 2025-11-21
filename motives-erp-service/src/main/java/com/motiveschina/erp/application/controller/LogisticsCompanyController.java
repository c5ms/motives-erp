package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.LogisticsCompanyConverter;
import com.motiveschina.erp.application.model.dto.LogisticsCompanyDto;
import com.motiveschina.erp.application.model.query.LogisticsCompanyQuery;
import com.motiveschina.erp.application.service.LogisticsCompanyService;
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
@Tag(name = "物流公司管理", description = "物流公司的管理接口")
@RequiredArgsConstructor
public class LogisticsCompanyController {

    private final LogisticsCompanyService logisticsCompanyService;
    private final LogisticsCompanyConverter logisticsCompanyConverter;

    @Operation(summary = "保存")
    @PostMapping("logisticsCompany.save")
    public LogisticsCompanyDto save(@Valid @RequestBody LogisticsCompanyDto dto) {
        var logisticsCompany = logisticsCompanyService.save(dto);
        return logisticsCompanyConverter.toDto(logisticsCompany);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("logisticsCompany.getById")
    public Optional<LogisticsCompanyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return logisticsCompanyConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("logisticsCompany.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        logisticsCompanyService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("logisticsCompany.submit")
    public LogisticsCompanyDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var logisticsCompany = logisticsCompanyService.submit(id);
        return logisticsCompanyConverter.toDto(logisticsCompany);
    }

    @Operation(summary = "启用")
    @PostMapping("logisticsCompany.enable")
    public LogisticsCompanyDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var logisticsCompany = logisticsCompanyService.enable(id);
        return logisticsCompanyConverter.toDto(logisticsCompany);
    }

    @Operation(summary = "禁用")
    @PostMapping("logisticsCompany.disable")
    public LogisticsCompanyDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var logisticsCompany = logisticsCompanyService.disable(id);
        return logisticsCompanyConverter.toDto(logisticsCompany);
    }

    @Operation(summary = "分页查询")
    @GetMapping("logisticsCompany.query")
    public PageResult<LogisticsCompanyDto> query(@ParameterObject LogisticsCompanyQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = logisticsCompanyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(logisticsCompanyConverter::toDto);
    }
}

