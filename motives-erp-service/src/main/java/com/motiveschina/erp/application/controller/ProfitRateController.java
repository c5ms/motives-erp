package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ProfitRateDto;
import com.motiveschina.erp.application.model.query.ProfitRateQuery;
import com.motiveschina.erp.application.service.ProfitRateService;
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
@Tag(name = "利润率配置管理", description = "利润率配置的管理接口")
@RequiredArgsConstructor
public class ProfitRateController {

    private final ProfitRateService service;

    @Operation(summary = "分页查询")
    @GetMapping("profitRate.query")
    public PageResult<ProfitRateDto> query(
        @ParameterObject ProfitRateQuery query,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "按ID查询")
    @GetMapping("profitRate.getById")
    public Optional<ProfitRateDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "保存")
    @PostMapping("profitRate.save")
    public ProfitRateDto save(@RequestBody ProfitRateDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("profitRate.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}