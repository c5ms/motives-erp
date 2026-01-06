package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialScheduleConverter;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialScheduleQuery;
import com.motiveschina.erp.application.service.MaterialScheduleService;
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

@RestController
@Tag(name = "物料满足计划管理", description = "物料满足计划的管理接口")
@RequiredArgsConstructor
public class MaterialScheduleController {

    private final MaterialScheduleService materialScheduleService;
    private final MaterialScheduleConverter materialScheduleConverter;

    @Operation(summary = "分页查询")
    @GetMapping("materialScheduleV2.query")
    public PageResult<MaterialScheduleDto> query(@ParameterObject MaterialScheduleQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialScheduleConverter::toDto);
    }

    @Operation(summary = "保存满足计划")
    @PostMapping("materialScheduleV2.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public MaterialScheduleDto saveSchedule(@Parameter(description = "物料需求计划ID") @RequestParam Long planId,
                                           @Valid @RequestBody MaterialScheduleDto dto) {
        var schedule = materialScheduleService.saveSchedule(planId, dto);
        return materialScheduleConverter.toDto(schedule);
    }

    @Operation(summary = "删除满足计划")
    @PostMapping("materialScheduleV2.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "满足计划ID") @RequestParam Long id) {
        materialScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据物料需求计划ID查询满足计划列表")
    @GetMapping("materialScheduleV2.listByPlanId")
    public List<MaterialScheduleDto> listByPlanId(@Parameter(description = "物料需求计划ID") @RequestParam Long planId) {
        var schedules = materialScheduleService.listByPlanId(planId);
        return schedules.stream().map(materialScheduleConverter::toDto).toList();
    }

    @Operation(summary = "批量保存满足计划")
    @PostMapping("materialScheduleV2.batchSaveSchedules")
    @Transactional(rollbackFor = Exception.class)
    public List<MaterialScheduleDto> batchSaveSchedules(@Valid @RequestBody List<MaterialScheduleDto> dtos) {
        var schedules = materialScheduleService.batchSaveSchedules(dtos);
        return schedules.stream().map(materialScheduleConverter::toDto).toList();
    }

}
