package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SalesOrderConverter;
import com.motiveschina.erp.application.converter.SalesOrderExecutionConverter;
import com.motiveschina.erp.application.converter.SalesOrderMaterialConverter;
import com.motiveschina.erp.application.model.command.SalesOrderExecutionSaveCommand;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderExecutionDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.SalesOrderExecutionQuery;
import com.motiveschina.erp.application.service.SalesOrderExecutionService;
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

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "订单执行计划管理", description = "订单执行计划的管理接口")
@RequiredArgsConstructor
public class SalesOrderExecutionController {

    private final SalesOrderExecutionService salesOrderExecutionService;
    private final SalesOrderExecutionConverter salesOrderExecutionConverter;
    private final SalesOrderConverter salesOrderConverter;
    private final SalesOrderMaterialConverter salesOrderMaterialConverter;

    @Operation(summary = "保存")
    @PostMapping("salesOrderExecution.save")
    public SalesOrderExecutionDto save(@Valid @RequestBody SalesOrderExecutionSaveCommand command) {
        var execution = salesOrderExecutionService.save(command);
        return salesOrderExecutionConverter.toDto(execution);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("salesOrderExecution.getById")
    public Optional<SalesOrderExecutionDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return salesOrderExecutionConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("salesOrderExecution.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        salesOrderExecutionService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("salesOrderExecution.query")
    public PageResult<SalesOrderExecutionDto> query(@ParameterObject SalesOrderExecutionQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = salesOrderExecutionService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(salesOrderExecutionConverter::toDto);
    }

    @Operation(summary = "添加订单")
    @PostMapping("salesOrderExecution.addOrders")
    public SalesOrderExecutionDto addOrders(@Parameter(description = "执行计划ID") @RequestParam Long executionId,
                                           @RequestBody List<Long> orderIds) {
        var execution = salesOrderExecutionService.addOrders(executionId, orderIds);
        return salesOrderExecutionConverter.toDto(execution);
    }

    @Operation(summary = "移除订单")
    @PostMapping("salesOrderExecution.removeOrders")
    public SalesOrderExecutionDto removeOrders(@Parameter(description = "执行计划ID") @RequestParam Long executionId,
                                              @RequestBody List<Long> orderIds) {
        var execution = salesOrderExecutionService.removeOrders(executionId, orderIds);
        return salesOrderExecutionConverter.toDto(execution);
    }

    @Operation(summary = "查询可以绑定到执行计划的订单列表")
    @GetMapping("salesOrderExecution.listAvailableOrders")
    public List<SalesOrderDto> listAvailableOrders(@Parameter(description = "执行计划ID") @RequestParam Long executionId) {
        var orders = salesOrderExecutionService.listAvailableOrders(executionId);
        return orders.stream().map(salesOrderConverter::toDto).toList();
    }

    @Operation(summary = "查询已绑定到执行计划的订单列表")
    @GetMapping("salesOrderExecution.listBoundOrders")
    public List<SalesOrderDto> listBoundOrders(@Parameter(description = "执行计划ID") @RequestParam Long executionId) {
        var orders = salesOrderExecutionService.listBoundOrders(executionId);
        return orders.stream().map(salesOrderConverter::toDto).toList();
    }

    @Operation(summary = "提交")
    @PostMapping("salesOrderExecution.submit")
    public SalesOrderExecutionDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var execution = salesOrderExecutionService.submit(id);
        return salesOrderExecutionConverter.toDto(execution);
    }

    @Operation(summary = "保存物料清单")
    @PostMapping("salesOrderExecution.saveMaterials")
    public List<SalesOrderMaterialDto> saveMaterials(@Parameter(description = "执行计划ID") @RequestParam Long executionId,
                                                     @RequestBody List<SalesOrderMaterialDto> materialDtos) {
        var materials = salesOrderExecutionService.saveMaterials(executionId, materialDtos);
        return materials.stream().map(salesOrderMaterialConverter::toDto).toList();
    }

    @Operation(summary = "删除物料清单")
    @PostMapping("salesOrderExecution.deleteMaterials")
    public void deleteMaterials(@Parameter(description = "执行计划ID") @RequestParam Long executionId,
                                @RequestBody List<Long> materialIds) {
        salesOrderExecutionService.deleteMaterials(executionId, materialIds);
    }
}

