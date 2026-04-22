package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.CustomerMarkupCoefficientDto;
import com.motiveschina.erp.application.model.query.CustomerMarkupCoefficientQuery;
import com.motiveschina.erp.application.service.CustomerMarkupCoefficientService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "客户加价系数管理", description = "客户加价系数的管理接口")
@RequiredArgsConstructor
public class CustomerMarkupCoefficientController {

    private final CustomerMarkupCoefficientService service;

    @Operation(summary = "分页查询")
    @GetMapping("customerMarkupCoefficient.query")
    public PageResult<CustomerMarkupCoefficientDto> query(
        @ParameterObject CustomerMarkupCoefficientQuery query,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "按ID查询")
    @GetMapping("customerMarkupCoefficient.getById")
    public Optional<CustomerMarkupCoefficientDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "保存")
    @PostMapping("customerMarkupCoefficient.save")
    public CustomerMarkupCoefficientDto save(@RequestBody CustomerMarkupCoefficientDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("customerMarkupCoefficient.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}