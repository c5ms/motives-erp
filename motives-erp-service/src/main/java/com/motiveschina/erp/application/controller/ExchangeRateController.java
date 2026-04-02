package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BizDictConverter;
import com.motiveschina.erp.application.model.command.ExchangeRateMaintainCommand;
import com.motiveschina.erp.application.model.dto.BizDictDto;
import com.motiveschina.erp.application.model.dto.MonthlyExchangeRateMonthDto;
import com.motiveschina.erp.application.model.dto.MonthlyExchangeRateSummaryDto;
import com.motiveschina.erp.application.service.ExchangeRateService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "汇率管理", description = "月度全局汇率维护与查询")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;
    private final BizDictConverter bizDictConverter;

    @Operation(summary = "维护月度汇率（全量币种）")
    @PostMapping("exchangeRate.maintain")
    public MonthlyExchangeRateMonthDto maintain(@Valid @RequestBody ExchangeRateMaintainCommand command) {
        return exchangeRateService.maintain(command);
    }

    @Operation(summary = "按年月查询汇率明细")
    @GetMapping("exchangeRate.getByYearMonth")
    public MonthlyExchangeRateMonthDto getByYearMonth(
        @Parameter(description = "年") @RequestParam int year,
        @Parameter(description = "月") @RequestParam int month
    ) {
        return exchangeRateService.getByYearMonth(year, month);
    }

    @Operation(summary = "月度汇率汇总列表")
    @GetMapping("exchangeRate.listMonthSummaries")
    public PageResult<MonthlyExchangeRateSummaryDto> listMonthSummaries(
        @Parameter(description = "年（可选）") @RequestParam(required = false) Integer year,
        @Parameter(description = "月（可选）") @RequestParam(required = false) Integer month,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var page = exchangeRateService.listMonthSummaries(year, month, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "复制最近一个有数据的月份到目标年月")
    @PostMapping("exchangeRate.copyFromLastMonth")
    public MonthlyExchangeRateMonthDto copyFromLastMonth(
        @Parameter(description = "目标年") @RequestParam int year,
        @Parameter(description = "目标月") @RequestParam int month
    ) {
        return exchangeRateService.copyFromLastMonth(year, month);
    }

    @Operation(summary = "启用币种字典（维护表单用）")
    @GetMapping("exchangeRate.listEnabledCurrencies")
    public List<BizDictDto> listEnabledCurrencies() {
        return exchangeRateService.listEnabledCurrencyDicts().stream()
            .map(bizDictConverter::toDto)
            .toList();
    }
}
