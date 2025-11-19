package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SupplierConverter;
import com.motiveschina.erp.application.model.dto.SupplierDto;
import com.motiveschina.erp.application.model.query.SupplierQuery;
import com.motiveschina.erp.application.service.SupplierService;
import com.motiveschina.erp.domain.common.partner.SupplierFilter;
import com.motiveschina.erp.domain.common.partner.SupplierRepository;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "供应商管理", description = "供应商接口")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;
    private final SupplierRepository supplierRepository;
    private final SupplierConverter supplierConverter;

    @Operation(summary = "保存供应商")
    @PostMapping("supplier.save")
    public SupplierDto save(@Valid @RequestBody SupplierDto dto) {
        var supplier = supplierService.save(dto);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "删除供应商")
    @PostMapping("supplier.delete")
    public void delete(@Parameter(description = "供应商ID") @RequestParam Long id) {
        supplierService.delete(id);
    }

    @Operation(summary = "停用供应商")
    @PostMapping("supplier.disable")
    public SupplierDto disable(@Parameter(description = "供应商ID") @RequestParam Long id) {
        var supplier = supplierService.disable(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "启用供应商")
    @PostMapping("supplier.enable")
    public SupplierDto enable(@Parameter(description = "供应商ID") @RequestParam Long id) {
        var supplier = supplierService.enable(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "提交供应商")
    @PostMapping("supplier.submit")
    public SupplierDto submit(@Parameter(description = "供应商ID") @RequestParam Long id) {
        var supplier = supplierService.submit(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "根据ID获取供应商")
    @GetMapping("supplier.getById")
    public SupplierDto getById(@Parameter(description = "供应商ID") @RequestParam Long id) {
        var supplier = supplierRepository.require(id);
        return supplierConverter.toDto(supplier);
    }

    @Operation(summary = "分页查询供应商")
    @GetMapping("supplier.query")
    public PageResult<SupplierDto> query(@ParameterObject SupplierQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var filter = SupplierFilter.builder()
            .supplierCode(query.getSupplierCode())
            .supplierName(query.getSupplierName())
            .status(query.getStatus())
            .isDisabled(query.getIsDisabled())
            .build();
        var page = supplierRepository.query(filter, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements()).map(supplierConverter::toDto);
    }
}

