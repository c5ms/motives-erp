package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionPlanConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionPlanQuery;
import com.motiveschina.erp.application.service.ProductionPlanService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@Tag(name = "生产计划管理", description = "生产计划的管理接口")
@RequiredArgsConstructor
public class ProductionPlanController {

    private final ProductionPlanService productionPlanService;
    private final ProductionPlanConverter productionPlanConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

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

    @Operation(summary = "保存排产记录")
    @PostMapping("productionPlan.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(@Parameter(description = "生产计划ID") @RequestParam Long planId,
                                              @Valid @RequestBody ProductionScheduleDto dto) {
        var schedule = productionPlanService.saveSchedule(planId, dto);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "删除排产记录")
    @PostMapping("productionPlan.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        productionPlanService.deleteSchedule(id);
    }

    @Operation(summary = "提交排产记录")
    @PostMapping("productionPlan.submitSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto submitSchedule(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        var schedule = productionPlanService.submitSchedule(id);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "取消排产记录")
    @PostMapping("productionPlan.cancelSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto cancelSchedule(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        var schedule = productionPlanService.cancelSchedule(id);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "完成排产")
    @PostMapping("productionPlan.completeSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionPlanDto completeSchedule(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanService.completeSchedule(planId);
        return productionPlanConverter.toDto(plan);
    }

    @Operation(summary = "重排")
    @PostMapping("productionPlan.unCompleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionPlanDto unCompleteSchedule(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanService.unCompleteSchedule(planId);
        return productionPlanConverter.toDto(plan);
    }

    @Operation(summary = "完成生产")
    @PostMapping("productionPlan.completeProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionPlanDto completeProduction(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanService.completeProduction(planId);
        return productionPlanConverter.toDto(plan);
    }

    @Operation(summary = "继续生产")
    @PostMapping("productionPlan.unCompleteProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionPlanDto unCompleteProduction(@Parameter(description = "生产计划ID") @RequestParam Long planId) {
        var plan = productionPlanService.unCompleteProduction(planId);
        return productionPlanConverter.toDto(plan);
    }
}
