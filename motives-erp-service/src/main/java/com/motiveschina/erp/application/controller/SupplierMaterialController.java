package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.SupplierMaterialConverter;
import com.motiveschina.erp.application.model.dto.SupplierMaterialDto;
import com.motiveschina.erp.application.model.dto.SupplierMaterialPriceDto;
import com.motiveschina.erp.application.model.query.SupplierMaterialQuery;
import com.motiveschina.erp.application.service.SupplierMaterialService;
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
@Tag(name = "供应商物料管理", description = "供应商物料的管理接口")
@RequiredArgsConstructor
public class SupplierMaterialController {

    private final SupplierMaterialService supplierMaterialService;
    private final SupplierMaterialConverter supplierMaterialConverter;

    @Operation(summary = "保存")
    @PostMapping("supplierMaterial.save")
    public SupplierMaterialDto save(@Valid @RequestBody SupplierMaterialDto dto) {
        var supplierMaterial = supplierMaterialService.save(dto);
        return supplierMaterialConverter.toDto(supplierMaterial);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("supplierMaterial.getById")
    public Optional<SupplierMaterialDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return supplierMaterialConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("supplierMaterial.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        supplierMaterialService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("supplierMaterial.submit")
    public SupplierMaterialDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var supplierMaterial = supplierMaterialService.submit(id);
        return supplierMaterialConverter.toDto(supplierMaterial);
    }

    @Operation(summary = "启用")
    @PostMapping("supplierMaterial.enable")
    public SupplierMaterialDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplierMaterial = supplierMaterialService.enable(id);
        return supplierMaterialConverter.toDto(supplierMaterial);
    }

    @Operation(summary = "禁用")
    @PostMapping("supplierMaterial.disable")
    public SupplierMaterialDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var supplierMaterial = supplierMaterialService.disable(id);
        return supplierMaterialConverter.toDto(supplierMaterial);
    }

    @Operation(summary = "分页查询")
    @GetMapping("supplierMaterial.query")
    public PageResult<SupplierMaterialDto> query(@ParameterObject SupplierMaterialQuery query,
                                                 @ParameterObject @PageableDefault(sort = {"supplierProductNo", "color", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = supplierMaterialService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(supplierMaterialConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("supplierMaterial.list")
    public List<SupplierMaterialDto> list(@ParameterObject SupplierMaterialQuery query,
                                          @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var supplierMaterials = supplierMaterialService.list(query, sort);
        return supplierMaterials.stream().map(supplierMaterialConverter::toDto).toList();
    }

    @Operation(summary = "新增价格")
    @PostMapping("supplierMaterial.createPrice")
    public SupplierMaterialPriceDto createPrice(@Valid @RequestBody SupplierMaterialPriceDto dto) {
        var price = supplierMaterialService.createPrice(dto);
        return supplierMaterialConverter.toPriceDto(price);
    }

    @Operation(summary = "删除价格")
    @PostMapping("supplierMaterial.deletePrice")
    public void deletePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        supplierMaterialService.deletePrice(priceId);
    }

    @Operation(summary = "启用价格")
    @PostMapping("supplierMaterial.enablePrice")
    public SupplierMaterialPriceDto enablePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        var price = supplierMaterialService.enablePrice(priceId);
        return supplierMaterialConverter.toPriceDto(price);
    }

    @Operation(summary = "禁用价格")
    @PostMapping("supplierMaterial.disablePrice")
    public SupplierMaterialPriceDto disablePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        var price = supplierMaterialService.disablePrice(priceId);
        return supplierMaterialConverter.toPriceDto(price);
    }
}
