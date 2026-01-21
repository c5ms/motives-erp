package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SupplierV2Converter;
import com.motiveschina.erp.application.model.dto.SupplierV2Dto;
import com.motiveschina.erp.application.model.query.SupplierV2Query;
import com.motiveschina.erp.application.service.SupplierV2Service;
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
@Tag(name = "供应商管理 v2", description = "供应商的管理接口 v2")
@RequiredArgsConstructor
public class SupplierV2Controller {

    private final SupplierV2Service supplierV2Service;
    private final SupplierV2Converter supplierV2Converter;

    @Operation(summary = "保存")
    @PostMapping("supplierV2.save")
    public SupplierV2Dto save(@Valid @RequestBody SupplierV2Dto dto) {
        var supplier = supplierV2Service.save(dto);
        return supplierV2Converter.toDto(supplier);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("supplierV2.getById")
    public Optional<SupplierV2Dto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return supplierV2Converter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("supplierV2.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        supplierV2Service.delete(id);
    }

    @Operation(summary = "启用")
    @PostMapping("supplierV2.enable")
    public SupplierV2Dto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierV2Service.enable(id);
        return supplierV2Converter.toDto(supplier);
    }

    @Operation(summary = "禁用")
    @PostMapping("supplierV2.disable")
    public SupplierV2Dto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierV2Service.disable(id);
        return supplierV2Converter.toDto(supplier);
    }

    @Operation(summary = "提交")
    @PostMapping("supplierV2.submit")
    public SupplierV2Dto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var supplier = supplierV2Service.submit(id);
        return supplierV2Converter.toDto(supplier);
    }

    @Operation(summary = "分页查询")
    @GetMapping("supplierV2.query")
    public PageResult<SupplierV2Dto> query(@ParameterObject SupplierV2Query query,
                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = supplierV2Service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(supplierV2Converter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("supplierV2.list")
    public List<SupplierV2Dto> list(@ParameterObject SupplierV2Query query,
                                    @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var suppliers = supplierV2Service.listSuppliers(query, sort);
        return suppliers.stream().map(supplierV2Converter::toDto).toList();
    }
}
