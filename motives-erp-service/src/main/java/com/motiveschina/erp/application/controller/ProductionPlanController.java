package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionPlanConverter;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.ProductionPlanService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "生产计划管理", description = "生产计划的管理接口")
@RequiredArgsConstructor
public class ProductionPlanController {

    private final ProductionPlanService productionPlanService;
    private final ProductionPlanConverter productionPlanConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionPlan.getById")
    public Optional<ProductionPlanDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionPlanConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionPlan.query")
    public PageResult<ProductionPlanDto> query(@ParameterObject ProductionPlanQuery query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionPlanConverter::toDto);
    }
}
