package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryConverter;
import com.motiveschina.erp.application.converter.ProductionReportConverter;
import com.motiveschina.erp.application.model.dto.FactoryDto;
import com.motiveschina.erp.application.model.dto.ProductionReportDto;
import com.motiveschina.erp.application.model.query.ProductionReportQuery;
import com.motiveschina.erp.application.service.ProductionReportService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "生产日报管理", description = "生产日报的管理接口")
@RequiredArgsConstructor
public class ProductionReportController {

    private final ProductionReportService productionReportService;
    private final ProductionReportConverter productionReportConverter;
    private final FactoryConverter factoryConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionReport.getById")
    public Optional<ProductionReportDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionReportConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionReport.query")
    public PageResult<ProductionReportDto> query(@ParameterObject ProductionReportQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionReportService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionReportConverter::toDto);
    }

    @Operation(summary = "根据生产需求ID查询日报列表")
    @GetMapping("productionReport.listByPlanId")
    public List<ProductionReportDto> listByPlanId(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var reports = productionReportService.listByPlanId(planId);
        return reports.stream().map(productionReportConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "保存生产日报")
    @PostMapping("productionReport.save")
    @Transactional(rollbackFor = Exception.class)
    public ProductionReportDto save(@Valid @RequestBody ProductionReportDto dto) {
        var report = productionReportService.save(dto);
        return productionReportConverter.toDto(report);
    }

    @Operation(summary = "删除生产日报")
    @PostMapping("productionReport.delete")
    @Transactional(rollbackFor = Exception.class)
    public void delete(@Parameter(description = "生产日报ID") @RequestParam Long id) {
        productionReportService.delete(id);
    }

    @Operation(summary = "获取可报工工厂列表")
    @GetMapping("productionReport.getAvailableFactories")
    public List<FactoryDto> getAvailableFactories(@Parameter(description = "生产需求ID") @RequestParam Long planId) {
        var factories = productionReportService.getAvailableFactories(planId);
        return factories.stream().map(factoryConverter::toDto).collect(Collectors.toList());
    }
}
