package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.InventoryTransferOrderConverter;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderDto;
import com.motiveschina.erp.application.model.dto.InventoryTransferOrderItemDto;
import com.motiveschina.erp.application.model.query.InventoryTransferOrderQuery;
import com.motiveschina.erp.application.service.InventoryTransferOrderService;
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

@RestController
@Tag(name = "库存调拨管理", description = "库存调拨的管理接口")
@RequiredArgsConstructor
public class InventoryTransferOrderController {

    private final InventoryTransferOrderService inventoryTransferOrderService;
    private final InventoryTransferOrderConverter inventoryTransferOrderConverter;

    @Operation(summary = "分页查询")
    @GetMapping("inventoryTransferOrder.query")
    public PageResult<InventoryTransferOrderDto> query(@ParameterObject InventoryTransferOrderQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryTransferOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(inventoryTransferOrderConverter::toDto);
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("inventoryTransferOrder.getById")
    public InventoryTransferOrderDto getById(@Parameter(description = "调拨单ID") @RequestParam Long id) {
        var transfer = inventoryTransferOrderService.getById(id)
            .orElseThrow(() -> new RuntimeException("调拨单不存在"));
        return inventoryTransferOrderConverter.toDto(transfer);
    }

    @Operation(summary = "保存调拨单")
    @PostMapping("inventoryTransferOrder.save")
    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrderDto save(@Valid @RequestBody InventoryTransferOrderDto dto) {
        var transfer = inventoryTransferOrderService.save(dto);
        return inventoryTransferOrderConverter.toDto(transfer);
    }

    @Operation(summary = "删除调拨单")
    @PostMapping("inventoryTransferOrder.delete")
    @Transactional(rollbackFor = Exception.class)
    public void delete(@Parameter(description = "调拨单ID") @RequestParam Long id) {
        inventoryTransferOrderService.delete(id);
    }

    @Operation(summary = "提交调拨单")
    @PostMapping("inventoryTransferOrder.submit")
    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrderDto submit(@Parameter(description = "调拨单ID") @RequestParam Long id) {
        var transfer = inventoryTransferOrderService.submit(id);
        return inventoryTransferOrderConverter.toDto(transfer);
    }

    @Operation(summary = "完成调拨单")
    @PostMapping("inventoryTransferOrder.completed")
    @Transactional(rollbackFor = Exception.class)
    public InventoryTransferOrderDto completed(@Parameter(description = "调拨单ID") @RequestParam Long id) {
        var transfer = inventoryTransferOrderService.completed(id);
        return inventoryTransferOrderConverter.toDto(transfer);
    }

    @Operation(summary = "保存调拨单明细")
    @PostMapping("inventoryTransferOrder.saveItems")
    @Transactional(rollbackFor = Exception.class)
    public List<InventoryTransferOrderItemDto> saveItems(@Parameter(description = "调拨单ID") @RequestParam Long transferId,
                                                         @RequestBody List<Long> materialTransferIds) {
        var items = inventoryTransferOrderService.saveItems(transferId, materialTransferIds);
        return items.stream().map(inventoryTransferOrderConverter::toItemDto).toList();
    }

    @Operation(summary = "删除调拨单明细")
    @PostMapping("inventoryTransferOrder.deleteItems")
    @Transactional(rollbackFor = Exception.class)
    public void deleteItems(@Parameter(description = "调拨单ID") @RequestParam Long transferId,
                            @RequestBody List<Long> itemIds) {
        inventoryTransferOrderService.deleteItems(transferId, itemIds);
    }
}
