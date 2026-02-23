package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialTypeDto;
import com.motiveschina.erp.application.service.MaterialTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "物料分类管理", description = "物料分类的管理接口")
@RequiredArgsConstructor
public class MaterialTypeController {

    private final MaterialTypeService materialTypeService;

    @Operation(summary = "保存")
    @PostMapping("materialType.save")
    public MaterialTypeDto save(@Valid @RequestBody MaterialTypeDto dto) {
        return materialTypeService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialType.getById")
    public Optional<MaterialTypeDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialTypeService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialType.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialTypeService.delete(id);
    }

    @Operation(summary = "查询所有")
    @GetMapping("materialType.listAll")
    public List<MaterialTypeDto> listAll() {
        return materialTypeService.listAll();
    }
}
