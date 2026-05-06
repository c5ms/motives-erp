package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.FinancialCostReportDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.application.service.FinancialCostReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "财务成本报表")
@RequiredArgsConstructor
public class FinancialCostReportController {

    private final FinancialCostReportService service;

    @Operation(summary = "查询财务成本报表")
    @GetMapping("financialCostReport.query")
    public FinancialCostReportDto query(@ParameterObject FinancialCostReportQuery query) {
        return service.query(query);
    }
}