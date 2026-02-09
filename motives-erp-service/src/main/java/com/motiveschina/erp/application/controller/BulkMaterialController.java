package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkMaterialConverter;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.service.BulkMaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "大货物料管理", description = "大货物料的管理接口")
@RequiredArgsConstructor
public class BulkMaterialController {

    private final BulkMaterialService bulkMaterialService;
    private final BulkMaterialConverter bulkMaterialConverter;

    @Operation(summary = "保存物料")
    @PostMapping("bulkMaterial.saveMaterials")
    public List<BulkMaterialDto> saveMaterials(@Parameter(description = "groupId") @RequestParam Long groupId,
                                               @Valid @RequestBody List<BulkMaterialDto> materialDtos) {
        var materials = bulkMaterialService.saveMaterials(groupId, materialDtos);
        return materials.stream()
            .map(bulkMaterialConverter::toDto)
            .toList();
    }

    @Operation(summary = "删除物料")
    @PostMapping("bulkMaterial.deleteMaterials")
    public void deleteMaterials(@RequestBody List<Long> materialIds) {
        bulkMaterialService.deleteMaterials(materialIds);
    }

    @Operation(summary = "确认物料")
    @PostMapping("bulkMaterial.confirmMaterial")
    public BulkMaterialDto confirmMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = bulkMaterialService.confirmMaterial(materialId);
        return bulkMaterialConverter.toDto(material);
    }

    @Operation(summary = "撤销物料")
    @PostMapping("bulkMaterial.revokeMaterial")
    public BulkMaterialDto revokeMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = bulkMaterialService.revokeMaterial(materialId);
        return bulkMaterialConverter.toDto(material);
    }

}

