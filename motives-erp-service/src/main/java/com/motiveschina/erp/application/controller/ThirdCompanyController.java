package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ThirdCompanyConverter;
import com.motiveschina.erp.application.model.dto.ThirdCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdCompanyQuery;
import com.motiveschina.erp.application.service.ThirdCompanyService;
import com.motiveschina.erp.domain.sys.partner.ThirdCompanyRepository;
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
@Tag(name = "三方公司管理", description = "三方公司的管理接口")
@RequiredArgsConstructor
public class ThirdCompanyController {

    private final ThirdCompanyService thirdCompanyService;
    private final ThirdCompanyConverter thirdCompanyConverter;
    private final ThirdCompanyRepository thirdCompanyRepository;

    @Operation(summary = "保存")
    @PostMapping("thirdCompany.save")
    public ThirdCompanyDto save(@Valid @RequestBody ThirdCompanyDto dto) {
        var thirdCompany = thirdCompanyService.save(dto);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("thirdCompany.getById")
    public Optional<ThirdCompanyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return thirdCompanyRepository.findById(id).map(thirdCompanyConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("thirdCompany.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        thirdCompanyService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("thirdCompany.submit")
    public ThirdCompanyDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var thirdCompany = thirdCompanyService.submit(id);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Operation(summary = "启用")
    @PostMapping("thirdCompany.enable")
    public ThirdCompanyDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var thirdCompany = thirdCompanyService.enable(id);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Operation(summary = "禁用")
    @PostMapping("thirdCompany.disable")
    public ThirdCompanyDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var thirdCompany = thirdCompanyService.disable(id);
        return thirdCompanyConverter.toDto(thirdCompany);
    }

    @Operation(summary = "分页查询")
    @GetMapping("thirdCompany.query")
    public PageResult<ThirdCompanyDto> query(@ParameterObject ThirdCompanyQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = thirdCompanyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(thirdCompanyConverter::toDto);
    }
}
