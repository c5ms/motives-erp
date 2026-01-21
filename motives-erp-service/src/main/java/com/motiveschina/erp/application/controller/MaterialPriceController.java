package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPriceConverter;
import com.motiveschina.erp.application.model.command.MaterialPriceSaveCommand;
import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.query.MaterialPriceQuery;
import com.motiveschina.erp.application.service.MaterialPriceService;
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

@RestController
@Tag(name = "物料价格管理", description = "物料价格的管理接口")
@RequiredArgsConstructor
public class MaterialPriceController {

    private final MaterialPriceService materialPriceService;
    private final MaterialPriceConverter materialPriceConverter;

    @Operation(summary = "保存")
    @PostMapping("materialPrice.save")
    public MaterialPriceDto save(@Valid @RequestBody MaterialPriceSaveCommand command) {
        var price = materialPriceService.save(command);
        return materialPriceConverter.toDto(price);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPrice.submit")
    public MaterialPriceDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var price = materialPriceService.submit(id);
        return materialPriceConverter.toDto(price);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPrice.getById")
    public MaterialPriceDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        var price = materialPriceService.getById(id);
        return materialPriceConverter.toDto(price);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPrice.query")
    public PageResult<MaterialPriceDto> query(@ParameterObject MaterialPriceQuery query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPriceService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPriceConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPrice.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPriceService.delete(id);
    }

    @Operation(summary = "根据物料ID查询可用价格列表")
    @GetMapping("materialPrice.listByMaterialId")
    public List<MaterialPriceDto> listByMaterialId(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var prices = materialPriceService.listByMaterialId(materialId);
        return prices.stream().map(materialPriceConverter::toDto).toList();
    }
}
