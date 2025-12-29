package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkOrderItemDto;
import com.motiveschina.erp.application.model.dto.BulkOrderSampleDto;
import com.motiveschina.erp.application.model.query.BulkOrderQuery;
import com.motiveschina.erp.application.service.BulkOrderService;
import com.motiveschina.erp.domain.shared.no.No;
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
@Tag(name = "大货管理", description = "大货订单的管理接口")
@RequiredArgsConstructor
public class BulkOrderController {

    private final BulkOrderService bulkOrderService;
    private final BulkOrderConverter bulkOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("bulkOrder.save")
    public BulkOrderDto save(@Validated @RequestBody BulkOrderDto dto) {
        var bulkOrder = bulkOrderService.save(dto);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkOrder.getById")
    public Optional<BulkOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkOrderConverter.toDto(id);
    }

    @Operation(summary = "根据订单编号获取")
    @GetMapping("bulkOrder.getByNo")
    public Optional<BulkOrderDto> getByNo(@Parameter(description = "订单编号") @RequestParam No no) {
        return bulkOrderConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkOrder.query")
    public PageResult<BulkOrderDto> query(@ParameterObject BulkOrderQuery query,
                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(bulkOrderConverter::toDto);
    }


    @Operation(summary = "删除")
    @PostMapping("bulkOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("bulkOrder.submit")
    public BulkOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var bulkOrder = bulkOrderService.submit(id);
        return bulkOrderConverter.toDto(bulkOrder);
    }

    @Operation(summary = "保存订单明细")
    @PostMapping("bulkOrder.saveItems")
    public List<BulkOrderItemDto> saveItems(@Parameter(description = "订单ID") @RequestParam Long orderId,
                                            @RequestBody List<BulkOrderItemDto> itemDtos) {
        var items = bulkOrderService.saveItems(orderId, itemDtos);
        return items.stream().map(bulkOrderConverter::toItemDto).toList();
    }

    @Operation(summary = "删除订单明细")
    @PostMapping("bulkOrder.deleteItems")
    public void deleteItems(@Parameter(description = "订单ID") @RequestParam Long orderId,
                            @RequestBody List<Long> itemIds) {
        bulkOrderService.deleteItems(orderId, itemIds);
    }

    @Operation(summary = "保存订单样品明细")
    @PostMapping("bulkOrder.saveSamples")
    public List<BulkOrderSampleDto> saveSamples(@Parameter(description = "订单ID") @RequestParam Long orderId,
                                                @RequestBody List<BulkOrderSampleDto> sampleDtos) {
        var items = bulkOrderService.saveSamples(orderId, sampleDtos);
        return items.stream().map(bulkOrderConverter::toSampleDto).toList();
    }

    @Operation(summary = "删除订单样品明细")
    @PostMapping("bulkOrder.deleteSamples")
    public void deleteSamples(@Parameter(description = "订单ID") @RequestParam Long orderId,
                              @RequestBody List<Long> sampleIds) {
        bulkOrderService.deleteSamples(orderId, sampleIds);
    }

}

