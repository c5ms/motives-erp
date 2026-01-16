package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.FactoryMaterialReturnConverter;
import com.motiveschina.erp.application.converter.InventoryConverter;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReturnItemDto;
import com.motiveschina.erp.application.model.dto.InventoryDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialReturnQuery;
import com.motiveschina.erp.application.service.FactoryMaterialReturnService;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "工厂核料单管理", description = "工厂核料单的管理接口")
@RequiredArgsConstructor
public class FactoryMaterialReturnController {

    private final FactoryMaterialReturnService factoryMaterialReturnService;
    private final FactoryMaterialReturnConverter factoryMaterialReturnConverter;
    private final InventoryConverter inventoryConverter;
    private final BulkOrderConverter bulkOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("factoryMaterialReturn.save")
    public FactoryMaterialReturnDto save(@Valid @RequestBody FactoryMaterialReturnDto dto) {
        var returnSlip = factoryMaterialReturnService.save(dto);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("factoryMaterialReturn.getById")
    public Optional<FactoryMaterialReturnDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryMaterialReturnConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("factoryMaterialReturn.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        factoryMaterialReturnService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("factoryMaterialReturn.query")
    public PageResult<FactoryMaterialReturnDto> query(@ParameterObject FactoryMaterialReturnQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryMaterialReturnService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(factoryMaterialReturnConverter::toDto);
    }

    @Operation(summary = "查询可做核料单的库存")
    @GetMapping("factoryMaterialReturn.queryAvailableInventories")
    public List<InventoryDto> queryAvailableInventories(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId) {
        var result = factoryMaterialReturnService.queryAvailableInventories(returnSlipId);
        return result.stream()
            .map(inventoryConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从库存添加核料单条目")
    @PostMapping("factoryMaterialReturn.addItemsFromInventories")
    public FactoryMaterialReturnDto addItemsFromInventories(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId,
                                                             @RequestBody List<Long> inventoryIds) {
        var returnSlip = factoryMaterialReturnService.addItemsFromInventories(returnSlipId, inventoryIds);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "删除核料单条目")
    @PostMapping("factoryMaterialReturn.removeItem")
    public FactoryMaterialReturnDto removeItem(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId,
                                               @Parameter(description = "核料单条目ID") @RequestParam Long itemId) {
        var returnSlip = factoryMaterialReturnService.removeItem(returnSlipId, itemId);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "批量更新核料单条目")
    @PostMapping("factoryMaterialReturn.updateItems")
    public FactoryMaterialReturnDto updateItems(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId,
                                                @Valid @RequestBody List<FactoryMaterialReturnItemDto> itemDtos) {
        var returnSlip = factoryMaterialReturnService.updateItems(returnSlipId, itemDtos);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "提交")
    @PostMapping("factoryMaterialReturn.submit")
    public FactoryMaterialReturnDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var returnSlip = factoryMaterialReturnService.submit(id);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "撤销")
    @PostMapping("factoryMaterialReturn.revoke")
    public FactoryMaterialReturnDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var returnSlip = factoryMaterialReturnService.revoke(id);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }

    @Operation(summary = "查询可用订单")
    @GetMapping("factoryMaterialReturn.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId) {
        var result = factoryMaterialReturnService.listAvailableOrders(returnSlipId);
        return result.stream()
            .map(bulkOrderConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从订单添加核料单条目")
    @PostMapping("factoryMaterialReturn.addItemsFromOrders")
    public FactoryMaterialReturnDto addItemsFromOrders(@Parameter(description = "核料单ID") @RequestParam Long returnSlipId,
                                                        @RequestBody List<Long> orderIds) {
        var returnSlip = factoryMaterialReturnService.addItemsFromOrders(returnSlipId, orderIds);
        return factoryMaterialReturnConverter.toDto(returnSlip);
    }
}
