package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.AmoebaConsolidatedCostReportDto;
import com.motiveschina.erp.application.model.query.FinancialCostReportQuery;
import com.motiveschina.erp.application.service.AmoebaConsolidatedCostReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "阿米巴合并成本报表")
@RequiredArgsConstructor
public class AmoebaConsolidatedCostReportController {

    private final AmoebaConsolidatedCostReportService service;

    @Operation(summary = "查询阿米巴合并成本报表")
    @GetMapping("amoebaConsolidatedCostReport.query")
    public AmoebaConsolidatedCostReportDto query(@ParameterObject FinancialCostReportQuery query) {
        return service.query(query);
    }
}