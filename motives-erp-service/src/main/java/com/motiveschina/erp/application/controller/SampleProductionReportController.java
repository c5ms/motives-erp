package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SampleProductionReportDto;
import com.motiveschina.erp.application.service.SampleProductionReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "打样报产", description = "打样报产管理接口")
@RequiredArgsConstructor
public class SampleProductionReportController {

    private final SampleProductionReportService sampleProductionReportService;

    @Operation(summary = "根据排产ID获取报产列表")
    @GetMapping("sampleProductionReport.listByScheduleId")
    public java.util.List<SampleProductionReportDto> listByScheduleId(@Parameter(description = "排产ID") @RequestParam Long scheduleId) {
        return sampleProductionReportService.listByScheduleId(scheduleId);
    }

    @Operation(summary = "保存")
    @PostMapping("sampleProductionReport.save")
    public SampleProductionReportDto save(@Validated @RequestBody SampleProductionReportDto dto) {
        return sampleProductionReportService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("sampleProductionReport.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        sampleProductionReportService.delete(id);
    }
}
