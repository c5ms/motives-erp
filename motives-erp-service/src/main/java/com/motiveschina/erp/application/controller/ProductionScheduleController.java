package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateScheduleProductionInfoCommand;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionScheduleQuery;
import com.motiveschina.erp.application.service.ProductionScheduleService;
import com.motiveschina.erp.domain.production.schedule.ProductionScheduleRepository;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "生产计划管理", description = "生产计划的管理接口")
@RequiredArgsConstructor
public class ProductionScheduleController {

    private final ProductionScheduleService productionScheduleService;
    private final ProductionScheduleConverter productionScheduleConverter;
    private final ProductionScheduleRepository productionScheduleRepository;

    @Operation(summary = "分页查询")
    @GetMapping("productionSchedule.query")
    public PageResult<ProductionScheduleDto> query(@ParameterObject ProductionScheduleQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionScheduleConverter::toDto);
    }


    @Operation(summary = "保存排产记录")
    @PostMapping("productionSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto saveSchedule(@Parameter(description = "生产需求ID") @RequestParam Long planId,
                                              @Valid @RequestBody ProductionScheduleDto dto) {
        var schedule = productionScheduleService.saveSchedule(planId, dto);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "删除排产记录")
    @PostMapping("productionSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        productionScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据生产需求ID查询排产列表")
    @GetMapping("productionSchedule.listByPlanId")
    public List<ProductionScheduleDto> listByPlanId(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var schedules = productionScheduleService.listByPlanId(planId);
        return schedules.stream().map(productionScheduleConverter::toDto).toList();
    }

    @Operation(summary = "根据ID获取排产记录")
    @GetMapping("productionSchedule.getById")
    public Optional<ProductionScheduleDto> getById(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        return productionScheduleRepository.findById(id).map(productionScheduleConverter::toDto);
    }

    @Operation(summary = "更新排产生产信息")
    @PostMapping("productionSchedule.updateScheduleProductionInfo")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto updateScheduleProductionInfo(@Parameter(description = "排产记录ID") @RequestParam Long id,
                                                              @Valid @RequestBody UpdateScheduleProductionInfoCommand command) {
        var schedule = productionScheduleService.updateScheduleProductionInfo(id, command);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "完成生产")
    @PostMapping("productionSchedule.completeProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto completeProduction(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        var schedule = productionScheduleService.completeProduction(id);
        return productionScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "继续生产")
    @PostMapping("productionSchedule.pendingProduction")
    @Transactional(rollbackFor = Exception.class)
    public ProductionScheduleDto pendingProduction(@Parameter(description = "排产记录ID") @RequestParam Long id) {
        var schedule = productionScheduleService.pendingProduction(id);
        return productionScheduleConverter.toDto(schedule);
    }

}
