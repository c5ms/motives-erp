package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.OverseasShipmentCostReportDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.application.service.OverseasShipmentCostReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "国外走货成本报表")
@RequiredArgsConstructor
public class OverseasShipmentCostReportController {

    private final OverseasShipmentCostReportService service;

    @Operation(summary = "查询国外走货成本报表")
    @GetMapping("overseasShipmentCostReport.query")
    public OverseasShipmentCostReportDto query(@ParameterObject FinancialCostReportQuery query) {
        return service.query(query);
    }
}