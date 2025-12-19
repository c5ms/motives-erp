package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SalesOrderConverter;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderItemDto;
import com.motiveschina.erp.application.model.dto.SalesOrderSampleDto;
import com.motiveschina.erp.application.model.query.SalesOrderQuery;
import com.motiveschina.erp.application.service.SalesOrderService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "销售订单管理", description = "销售订单的管理接口")
@RequiredArgsConstructor
public class SalesOrderController {

    private final SalesOrderService salesOrderService;
    private final SalesOrderConverter salesOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("salesOrder.save")
    public SalesOrderDto save(@Validated @RequestBody SalesOrderDto dto) {
        var salesOrder = salesOrderService.save(dto);
        return salesOrderConverter.toDto(salesOrder);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("salesOrder.getById")
    public Optional<SalesOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return salesOrderConverter.toDto(id);
    }

    @Operation(summary = "根据订单编号获取")
    @GetMapping("salesOrder.getByNo")
    public Optional<SalesOrderDto> getByNo(@Parameter(description = "订单编号") @RequestParam String no) {
        return salesOrderConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("salesOrder.query")
    public PageResult<SalesOrderDto> query(@ParameterObject SalesOrderQuery query,
                                           @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = salesOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(salesOrderConverter::toDto);
    }


    @Operation(summary = "删除")
    @PostMapping("salesOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        salesOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("salesOrder.submit")
    public SalesOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var salesOrder = salesOrderService.submit(id);
        return salesOrderConverter.toDto(salesOrder);
    }

    @Operation(summary = "保存订单明细")
    @PostMapping("salesOrder.saveItems")
    public List<SalesOrderItemDto> saveItems(@Parameter(description = "订单ID") @RequestParam Long orderId,
                                             @RequestBody List<SalesOrderItemDto> itemDtos) {
        var items = salesOrderService.saveItems(orderId, itemDtos);
        return items.stream().map(salesOrderConverter::toItemDto).toList();
    }

    @Operation(summary = "删除订单明细")
    @PostMapping("salesOrder.deleteItems")
    public void deleteItems(@Parameter(description = "订单ID") @RequestParam Long orderId,
                            @RequestBody List<Long> itemIds) {
        salesOrderService.deleteItems(orderId, itemIds);
    }

    @Operation(summary = "保存订单样品明细")
    @PostMapping("salesOrder.saveSamples")
    public List<SalesOrderSampleDto> saveSamples(@Parameter(description = "订单ID") @RequestParam Long orderId,
                                                 @RequestBody List<SalesOrderSampleDto> sampleDtos) {
        var items = salesOrderService.saveSamples(orderId, sampleDtos);
        return items.stream().map(salesOrderConverter::toSampleDto).toList();
    }

    @Operation(summary = "删除订单样品明细")
    @PostMapping("salesOrder.deleteSamples")
    public void deleteSamples(@Parameter(description = "订单ID") @RequestParam Long orderId,
                              @RequestBody List<Long> sampleIds) {
        salesOrderService.deleteSamples(orderId, sampleIds);
    }

    @Operation(summary = "申请排产")
    @PostMapping("salesOrder.applyProductionPlan")
    public SalesOrderDto applyProductionPlan(@Parameter(description = "订单ID") @RequestParam Long id) {
        var salesOrder = salesOrderService.applyProductionPlan(id);
        return salesOrderConverter.toDto(salesOrder);
    }

}

