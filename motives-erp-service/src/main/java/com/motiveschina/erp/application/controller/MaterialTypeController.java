package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialTypeConverter;
import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.application.service.MaterialTypeService;
import com.motiveschina.erp.domain.sys.material.MaterialTypeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Tag(name = "物料分类管理", description = "物料分类的管理接口")
@RequiredArgsConstructor
public class MaterialTypeController {

    private final MaterialTypeService materialTypeService;
    private final MaterialTypeConverter materialTypeConverter;
    private final MaterialTypeRepository materialTypeRepository;

    @Operation(summary = "保存")
    @PostMapping("materialType.save")
    public MaterialTypeDto save(@Valid @RequestBody MaterialTypeDto dto) {
        var materialType = materialTypeService.save(dto);
        return materialTypeConverter.toDto(materialType);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialType.getById")
    public Optional<MaterialTypeDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialTypeRepository.findById(id).map(materialTypeConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialType.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialTypeService.delete(id);
    }

    @Operation(summary = "查询所有")
    @GetMapping("materialType.listAll")
    public List<MaterialTypeDto> listAll() {
        var materialTypes = materialTypeService.listAll();
        return materialTypes.stream().map(materialTypeConverter::toDto).collect(Collectors.toList());
    }
}
