package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.InventoryCollateOrderConverter;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryCollateOrderSaveItemDto;
import com.motiveschina.erp.application.model.query.InventoryCollateOrderQuery;
import com.motiveschina.erp.application.service.InventoryCollateOrderService;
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
@Tag(name = "库存盘点单管理", description = "库存盘点单的管理接口")
@RequiredArgsConstructor
public class InventoryCollateOrderController {

    private final InventoryCollateOrderService inventoryCollateOrderService;
    private final InventoryCollateOrderConverter inventoryCollateOrderConverter;

    @Operation(summary = "分页查询")
    @GetMapping("inventoryCollateOrder.query")
    public PageResult<InventoryCollateOrderDto> query(@ParameterObject InventoryCollateOrderQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryCollateOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(inventoryCollateOrderConverter::toDto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("inventoryCollateOrder.getById")
    public Optional<InventoryCollateOrderDto> getById(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        return inventoryCollateOrderConverter.toDto(id);
    }

    @Operation(summary = "保存")
    @PostMapping("inventoryCollateOrder.save")
    public InventoryCollateOrderDto save(@Valid @RequestBody InventoryCollateOrderDto dto) {
        var order = inventoryCollateOrderService.save(dto);
        return inventoryCollateOrderConverter.toDto(order);
    }

    @Operation(summary = "删除")
    @PostMapping("inventoryCollateOrder.delete")
    public void delete(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        inventoryCollateOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("inventoryCollateOrder.submit")
    public InventoryCollateOrderDto submit(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        var order = inventoryCollateOrderService.submit(id);
        return inventoryCollateOrderConverter.toDto(order);
    }

    @Operation(summary = "完成")
    @PostMapping("inventoryCollateOrder.completed")
    public InventoryCollateOrderDto completed(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        var order = inventoryCollateOrderService.completed(id);
        return inventoryCollateOrderConverter.toDto(order);
    }

    @Operation(summary = "保存盘点单明细")
    @PostMapping("inventoryCollateOrder.saveItems")
    public void saveItems(@Parameter(description = "盘点单ID") @RequestParam Long orderId,
                         @Valid @RequestBody List<InventoryCollateOrderSaveItemDto> itemDtos) {
        inventoryCollateOrderService.saveItems(orderId, itemDtos);
    }

    @Operation(summary = "删除盘点单明细")
    @PostMapping("inventoryCollateOrder.deleteItems")
    public void deleteItems(@Parameter(description = "盘点单ID") @RequestParam Long orderId,
                           @RequestBody List<Long> itemIds) {
        inventoryCollateOrderService.deleteItems(orderId, itemIds);
    }
}
