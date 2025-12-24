package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPlanConverterV2;
import com.motiveschina.erp.application.model.dto.MaterialPlanDtoV2;
import com.motiveschina.erp.application.model.query.MaterialPlanQueryV2;
import com.motiveschina.erp.application.service.MaterialPlanServiceV2;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "物料需求计划管理", description = "物料需求计划的管理接口")
@RequiredArgsConstructor
public class MaterialPlanControllerV2 {

    private final MaterialPlanConverterV2 materialPlanConverterV2;
    private final MaterialPlanServiceV2 materialPlanServiceV2;

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPlanV2.getById")
    public Optional<MaterialPlanDtoV2> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPlanConverterV2.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPlanV2.query")
    public PageResult<MaterialPlanDtoV2> query(@ParameterObject MaterialPlanQueryV2 query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPlanServiceV2.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPlanConverterV2::toDto);
    }

    @Operation(summary = "完成采购")
    @PostMapping("materialPlanV2.completePurchase")
    public MaterialPlanDtoV2 completePurchase(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        var plan = materialPlanServiceV2.completePurchase(planId);
        return materialPlanConverterV2.toDto(plan);
    }

    @Operation(summary = "继续采购")
    @PostMapping("materialPlanV2.pendingPurchase")
    public MaterialPlanDtoV2 pendingPurchase(@Parameter(description = "物料计划ID") @RequestParam Long planId) {
        var plan = materialPlanServiceV2.pendingPurchase(planId);
        return materialPlanConverterV2.toDto(plan);
    }

}
