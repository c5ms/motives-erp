package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ThirdPartyCompanyConverter;
import com.motiveschina.erp.application.model.dto.ThirdPartyCompanyDto;
import com.motiveschina.erp.application.model.query.ThirdPartyCompanyQuery;
import com.motiveschina.erp.application.service.ThirdPartyCompanyService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "三方公司管理", description = "三方公司的管理接口")
@RequiredArgsConstructor
public class ThirdPartyCompanyController {

    private final ThirdPartyCompanyService thirdPartyCompanyService;
    private final ThirdPartyCompanyConverter thirdPartyCompanyConverter;

    @Operation(summary = "保存")
    @PostMapping("thirdPartyCompany.save")
    public ThirdPartyCompanyDto save(@Valid @RequestBody ThirdPartyCompanyDto dto) {
        var thirdPartyCompany = thirdPartyCompanyService.save(dto);
        return thirdPartyCompanyConverter.toDto(thirdPartyCompany);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("thirdPartyCompany.getById")
    public Optional<ThirdPartyCompanyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return thirdPartyCompanyConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("thirdPartyCompany.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        thirdPartyCompanyService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("thirdPartyCompany.query")
    public PageResult<ThirdPartyCompanyDto> query(@ParameterObject ThirdPartyCompanyQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = thirdPartyCompanyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(thirdPartyCompanyConverter::toDto);
    }

    @Operation(summary = "检查公司全称是否已存在")
    @GetMapping("thirdPartyCompany.existsFullName")
    public boolean existsFullName(@Parameter(description = "公司全称") @RequestParam String fullName,
                                  @Parameter(description = "ID") @RequestParam(required = false) Long id) {
        return thirdPartyCompanyService.existsFullName(fullName, id);
    }
}


