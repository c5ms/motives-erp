package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.TaxRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateCountryDto;
import com.motiveschina.erp.application.model.dto.MonthlyTaxRateSummaryDto;
import com.motiveschina.erp.application.model.dto.TaxRateDto;
import com.motiveschina.erp.application.model.vo.TaxRateMaintainResult;
import com.motiveschina.erp.application.service.MonthlyTaxRateService;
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
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

/**
 * 税率管理接口。
 * <p>
 * 提供税率配置的维护、查询功能，支持时间段管理。
 * </p>
 */
@RestController
@Tag(name = "税率管理", description = "税率配置维护与查询")
@RequiredArgsConstructor
public class MonthlyTaxRateController {

    private final MonthlyTaxRateService monthlyTaxRateService;

    @Operation(summary = "维护税率配置")
    @PostMapping("monthlyTaxRate.maintain")
    public TaxRateMaintainResult maintain(@Valid @RequestBody TaxRateMaintainCommand command) {
        return monthlyTaxRateService.maintain(command);
    }

    @Operation(summary = "按国家和时间段查询税率明细")
    @GetMapping("monthlyTaxRate.getByCountryAndDateRange")
    public MonthlyTaxRateCountryDto getByCountryAndDateRange(
        @Parameter(description = "国家编码") @RequestParam String country,
        @Parameter(description = "生效日期") @RequestParam LocalDate effectiveDate,
        @Parameter(description = "失效日期") @RequestParam LocalDate expiryDate
    ) {
        return monthlyTaxRateService.getByCountryAndDateRange(country, effectiveDate, expiryDate);
    }

    @Operation(summary = "按国家和日期查询生效的税率")
    @GetMapping("monthlyTaxRate.findByCountryAndDate")
    public List<TaxRateDto> findByCountryAndDate(
        @Parameter(description = "国家编码") @RequestParam String country,
        @Parameter(description = "日期") @RequestParam LocalDate date
    ) {
        return monthlyTaxRateService.findByCountryAndDate(country, date);
    }

    @Operation(summary = "税率配置汇总列表")
    @GetMapping("monthlyTaxRate.listSummaries")
    public PageResult<MonthlyTaxRateSummaryDto> listSummaries(
        @Parameter(description = "国家（可选）") @RequestParam(required = false) String country,
        @Parameter(description = "生效日期起（可选）") @RequestParam(required = false) LocalDate effectiveDateFrom,
        @Parameter(description = "生效日期止（可选）") @RequestParam(required = false) LocalDate effectiveDateTo,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var page = monthlyTaxRateService.listSummaries(country, effectiveDateFrom, effectiveDateTo, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

@Operation(summary = "删除税率配置")
  @DeleteMapping("monthlyTaxRate.deleteByCountryAndDateRange")
  public void deleteByCountryAndDateRange(
    @Parameter(description = "国家编码") @RequestParam String country,
    @Parameter(description = "生效日期") @RequestParam LocalDate effectiveDate,
    @Parameter(description = "失效日期") @RequestParam LocalDate expiryDate
  ) {
    monthlyTaxRateService.deleteByCountryAndDateRange(country, effectiveDate, expiryDate);
  }
}