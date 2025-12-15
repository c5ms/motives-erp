package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionPlanConverter;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.ProductionPlanService;
import com.motiveschina.erp.application.service.support.ProductionPlanManager;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "生产计划管理", description = "生产计划的管理接口")
@RequiredArgsConstructor
public class ProductionPlanController {

    private final ProductionPlanService productionPlanService;
    private final ProductionPlanConverter productionPlanConverter;
    private final ProductionPlanManager productionPlanManager;

    @Operation(summary = "分页查询")
    @GetMapping("productionPlan.query")
    public PageResult<ProductionPlanDto> query(@ParameterObject ProductionPlanQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionPlanConverter::toDto);
    }

    @Operation(summary = "排产完成")
    @PostMapping("productionPlan.completeSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void completeSchedule(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        productionPlanManager.completeSchedule(planId);
    }

    @Operation(summary = "生产完成")
    @PostMapping("productionPlan.completeProduction")
    @Transactional(rollbackFor = Exception.class)
    public void completeProduction(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        productionPlanManager.completeProduction(planId);
    }
}
