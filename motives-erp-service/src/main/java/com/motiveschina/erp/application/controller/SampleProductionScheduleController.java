package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.SampleProductionScheduleCommand;
import com.motiveschina.erp.application.model.dto.SampleProductionScheduleDto;
import com.motiveschina.erp.application.model.query.SampleProductionScheduleQuery;
import com.motiveschina.erp.application.service.SampleProductionScheduleService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "打样排产", description = "打样排产管理接口")
@RequiredArgsConstructor
public class SampleProductionScheduleController {

    private final SampleProductionScheduleService sampleProductionScheduleService;

    @Operation(summary = "根据ID获取")
    @GetMapping("sampleProductionSchedule.getById")
    public Optional<SampleProductionScheduleDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleProductionScheduleService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("sampleProductionSchedule.query")
    public PageResult<SampleProductionScheduleDto> query(@ParameterObject SampleProductionScheduleQuery query,
                                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sampleProductionScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "排产")
    @PostMapping("sampleProductionSchedule.schedule")
    public SampleProductionScheduleDto schedule(@Validated @RequestBody SampleProductionScheduleCommand command) {
        return sampleProductionScheduleService.schedule(command);
    }

    @Operation(summary = "完成")
    @PostMapping("sampleProductionSchedule.complete")
    public SampleProductionScheduleDto complete(@Parameter(description = "排产ID") @RequestParam Long id) {
        return sampleProductionScheduleService.complete(id);
    }

    @Operation(summary = "开始收料")
    @PostMapping("sampleProductionSchedule.startReceiving")
    public SampleProductionScheduleDto startReceiving(@Parameter(description = "排产ID") @RequestParam Long id) {
        return sampleProductionScheduleService.startReceiving(id);
    }

    @Operation(summary = "确认收料")
    @PostMapping("sampleProductionSchedule.confirmReceive")
    public SampleProductionScheduleDto confirmReceive(@Parameter(description = "排产ID") @RequestParam Long id) {
        return sampleProductionScheduleService.confirmReceive(id);
    }

    @Operation(summary = "开始生产")
    @PostMapping("sampleProductionSchedule.startProduction")
    public SampleProductionScheduleDto startProduction(@Parameter(description = "排产ID") @RequestParam Long id) {
        return sampleProductionScheduleService.startProduction(id);
    }

    @Operation(summary = "质检")
    @PostMapping("sampleProductionSchedule.qualityCheck")
    public SampleProductionScheduleDto qualityCheck(@Parameter(description = "排产ID") @RequestParam Long id) {
        return sampleProductionScheduleService.qualityCheck(id);
    }
}
