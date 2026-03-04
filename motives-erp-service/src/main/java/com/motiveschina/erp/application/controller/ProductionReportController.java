package com.motiveschina.erp.application.controller;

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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "生产日报管理", description = "生产日报的管理接口")
@RequiredArgsConstructor
public class ProductionReportController {

    private final ProductionReportService productionReportService;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionReport.getById")
    public Optional<ProductionReportDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionReportService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionReport.query")
    public PageResult<ProductionReportDto> query(@ParameterObject ProductionReportQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionReportService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据大货订单 ID 查询日报列表")
    @GetMapping("productionReport.listByBulkOrderId")
    public List<ProductionReportDto> listByBulkOrderId(@Parameter(description = "大货订单 ID") @RequestParam Long bulkOrderId) {
        return productionReportService.listByBulkOrderId(bulkOrderId);
    }

    @Operation(summary = "保存生产日报")
    @PostMapping("productionReport.save")
    @Transactional(rollbackFor = Exception.class)
    public ProductionReportDto save(@Valid @RequestBody ProductionReportDto dto) {
        return productionReportService.save(dto);
    }

    @Operation(summary = "删除生产日报")
    @PostMapping("productionReport.delete")
    @Transactional(rollbackFor = Exception.class)
    public void delete(@Parameter(description = "生产日报ID") @RequestParam Long id) {
        productionReportService.delete(id);
    }

    @Operation(summary = "获取可报工工厂列表")
    @GetMapping("productionReport.getAvailableFactories")
    public List<FactoryDto> getAvailableFactories(@Parameter(description = "大货订单 ID") @RequestParam Long bulkOrderId) {
        return productionReportService.getAvailableFactories(bulkOrderId);
    }
}
