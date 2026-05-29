package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.DomesticShipmentCostReportDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.application.service.DomesticShipmentCostReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "国内走货成本报表")
@RequiredArgsConstructor
public class DomesticShipmentCostReportController {

    private final DomesticShipmentCostReportService service;

    @Operation(summary = "查询国内走货成本报表")
    @GetMapping("domesticShipmentCostReport.query")
    public DomesticShipmentCostReportDto query(@ParameterObject FinancialCostReportQuery query) {
        return service.query(query);
    }
}