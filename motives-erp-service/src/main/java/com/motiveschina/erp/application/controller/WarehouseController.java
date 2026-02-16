package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.WarehouseConverter;
import com.motiveschina.erp.application.model.dto.WarehouseDto;
import com.motiveschina.erp.application.model.query.WarehouseQuery;
import com.motiveschina.erp.application.service.WarehouseService;
import com.motiveschina.erp.domain.sys.warehouse.WarehouseRepository;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "仓库管理", description = "仓库的管理接口")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;
    private final WarehouseConverter warehouseConverter;
    private final WarehouseRepository warehouseRepository;

    @Operation(summary = "保存")
    @PostMapping("warehouse.save")
    public WarehouseDto save(@Valid @RequestBody WarehouseDto dto) {
        var warehouse = warehouseService.save(dto);
        return warehouseConverter.toDto(warehouse);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("warehouse.getById")
    public Optional<WarehouseDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return warehouseRepository.findById(id).map(warehouseConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("warehouse.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        warehouseService.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("warehouse.enable")
    public WarehouseDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var warehouse = warehouseService.enable(id);
        return warehouseConverter.toDto(warehouse);
    }

    @Operation(summary = "禁用")
    @PostMapping("warehouse.disable")
    public WarehouseDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var warehouse = warehouseService.disable(id);
        return warehouseConverter.toDto(warehouse);
    }

    @Operation(summary = "提交")
    @PostMapping("warehouse.submit")
    public WarehouseDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var warehouse = warehouseService.submit(id);
        return warehouseConverter.toDto(warehouse);
    }

    @Operation(summary = "分页查询")
    @GetMapping("warehouse.query")
    public PageResult<WarehouseDto> query(@ParameterObject WarehouseQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = warehouseService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(warehouseConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("warehouse.list")
    public List<WarehouseDto> list(@ParameterObject WarehouseQuery query,
                                   @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var warehouses = warehouseService.list(query, sort);
        return warehouses.stream().map(warehouseConverter::toDto).toList();
    }
}
