package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.InventoryConverter;
import com.motiveschina.erp.application.converter.InventoryLogConverter;
import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.application.model.dto.InventoryLogDto;
import com.motiveschina.erp.application.model.query.InventoryQuery;
import com.motiveschina.erp.application.service.InventoryService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "物料库存", description = "物料库存的管理接口")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryConverter inventoryConverter;
    private final InventoryLogConverter inventoryLogConverter;

    @Operation(summary = "根据ID获取库存详情")
    @GetMapping("inventory.getById")
    public InventoryDto getById(@Parameter(description = "库存ID") @RequestParam Long id) {
        var inventory = inventoryService.getById(id);
        return inventoryConverter.toDto(inventory);
    }

    @Operation(summary = "查询库存日志列表")
    @GetMapping("inventory.listLogs")
    public List<InventoryLogDto> listLogs(@Parameter(description = "库存ID") @RequestParam Long inventoryId) {
        var logs = inventoryService.listLogs(inventoryId);
        return inventoryLogConverter.toDtos(logs);
    }

    @Operation(summary = "物料库存分页查询")
    @GetMapping("inventory.queryMaterial")
    public PageResult<InventoryDto> queryMaterial(@ParameterObject InventoryQuery query,
                                                  @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryService.queryMaterial(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(inventoryConverter::toDto);
    }

    @Operation(summary = "物料库存列表查询")
    @GetMapping("inventory.listMaterial")
    public List<InventoryDto> listMaterial(@ParameterObject InventoryQuery query,
                                           @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var inventories = inventoryService.listMaterial(query, sort);
        return inventories.stream().map(inventoryConverter::toDto).toList();
    }

    @Operation(summary = "调拨可用物料库存分页查询")
    @GetMapping("inventory.queryTransferMaterial")
    public PageResult<InventoryDto> queryTransferMaterial(@ParameterObject InventoryQuery query,
                                                          @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryService.queryTransferMaterial(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(inventoryConverter::toDto);
    }

    @Operation(summary = "成衣库存分页查询")
    @GetMapping("inventory.queryGarment")
    public PageResult<InventoryDto> queryGarment(@ParameterObject InventoryQuery query,
                                                 @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryService.queryGarment(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(inventoryConverter::toDto);
    }

    @Operation(summary = "成衣库存列表查询")
    @GetMapping("inventory.listGarment")
    public List<InventoryDto> listGarment(@ParameterObject InventoryQuery query,
                                          @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var inventories = inventoryService.listGarment(query, sort);
        return inventories.stream().map(inventoryConverter::toDto).toList();
    }
}

