package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.InventoryConverter;
import com.motiveschina.erp.application.model.dto.InventoryDto;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "库存管理", description = "库存的管理接口")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryConverter inventoryConverter;

    @Operation(summary = "分页查询")
    @GetMapping("inventory.query")
    public PageResult<InventoryDto> query(@ParameterObject InventoryQuery query,
                                          @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = inventoryService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(inventoryConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("inventory.list")
    public List<InventoryDto> list(@ParameterObject InventoryQuery query,
                                   @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var inventories = inventoryService.list(query, sort);
        return inventories.stream().map(inventoryConverter::toDto).toList();
    }
}

