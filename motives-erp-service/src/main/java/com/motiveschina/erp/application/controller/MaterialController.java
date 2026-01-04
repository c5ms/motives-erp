package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.application.service.MaterialService;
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
@Tag(name = "物料管理", description = "物料的管理接口")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;
    private final MaterialConverter materialConverter;

    @Operation(summary = "保存")
    @PostMapping("material.save")
    public MaterialDto save(@Valid @RequestBody MaterialDto dto) {
        var material = materialService.save(dto);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("material.getById")
    public Optional<MaterialDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("material.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("material.submit")
    public MaterialDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var material = materialService.submit(id);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "启用")
    @PostMapping("material.enable")
    public MaterialDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var material = materialService.enable(id);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "禁用")
    @PostMapping("material.disable")
    public MaterialDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var material = materialService.disable(id);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "分页查询")
    @GetMapping("material.query")
    public PageResult<MaterialDto> query(@ParameterObject MaterialQuery query,
                                         @ParameterObject @PageableDefault(sort = {"supplierProductNo", "color", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("material.list")
    public List<MaterialDto> list(@ParameterObject MaterialQuery query,
                                  @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var materials = materialService.list(query, sort);
        return materials.stream().map(materialConverter::toDto).toList();
    }

    @Operation(summary = "新增价格")
    @PostMapping("material.createPrice")
    public MaterialPriceDto createPrice(@Valid @RequestBody MaterialPriceDto dto) {
        var price = materialService.createPrice(dto);
        return materialConverter.toPriceDto(price);
    }

    @Operation(summary = "删除价格")
    @PostMapping("material.deletePrice")
    public void deletePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        materialService.deletePrice(priceId);
    }

    @Operation(summary = "启用价格")
    @PostMapping("material.enablePrice")
    public MaterialPriceDto enablePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        var price = materialService.enablePrice(priceId);
        return materialConverter.toPriceDto(price);
    }

    @Operation(summary = "禁用价格")
    @PostMapping("material.disablePrice")
    public MaterialPriceDto disablePrice(@Parameter(description = "价格ID") @RequestParam Long priceId) {
        var price = materialService.disablePrice(priceId);
        return materialConverter.toPriceDto(price);
    }
}

