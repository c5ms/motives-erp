package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SupplierConverter;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.application.service.SupplierService;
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
@Tag(name = "供应商管理", description = "供应商的管理接口")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;
    private final SupplierConverter supplierConverter;

    @Operation(summary = "保存")
    @PostMapping("supplier.save")
    public SupplierDto save(@Valid @RequestBody SupplierDto dto) {
        var supplier = supplierService.save(dto);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("supplier.getById")
    public Optional<SupplierDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return supplierConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("supplier.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        supplierService.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("supplier.enable")
    public SupplierDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierService.enable(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "禁用")
    @PostMapping("supplier.disable")
    public SupplierDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierService.disable(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "提交")
    @PostMapping("supplier.submit")
    public SupplierDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierService.submit(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "分页查询")
    @GetMapping("supplier.query")
    public PageResult<SupplierDto> query(@ParameterObject SupplierQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = supplierService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(supplierConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("supplier.list")
    public List<SupplierDto> list(@ParameterObject SupplierQuery query,
                                  @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var suppliers = supplierService.list(query, sort);
        return suppliers.stream().map(supplierConverter::toDto).toList();
    }
}

