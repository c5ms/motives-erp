package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseTestingFeeReportDto;
import com.motiveschina.erp.application.model.query.PurchaseTestingFeeReportQuery;
import com.motiveschina.erp.application.service.PurchaseTestingFeeReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "采购检测费统计表")
@RequiredArgsConstructor
public class PurchaseTestingFeeReportController {

    private final PurchaseTestingFeeReportService service;

    @Operation(summary = "查询采购检测费统计表")
    @GetMapping("purchaseTestingFeeReport.query")
    public PurchaseTestingFeeReportDto query(@ParameterObject PurchaseTestingFeeReportQuery query) {
        return service.query(query);
    }

}