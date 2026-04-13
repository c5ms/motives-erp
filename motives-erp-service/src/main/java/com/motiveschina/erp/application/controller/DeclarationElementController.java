package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.DeclarationElementSaveCommand;
import com.motiveschina.erp.application.model.dto.DeclarationElementDto;
import com.motiveschina.erp.application.service.DeclarationElementService;
import com.motiveschina.erp.domain.customs.DeclarationElementType;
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

import java.util.Optional;

@RestController
@Tag(name = "申报要素", description = "申报要素管理接口")
@RequiredArgsConstructor
public class DeclarationElementController {

    private final DeclarationElementService declarationElementService;

    @Operation(summary = "保存申报要素")
    @PostMapping("declarationElement.save")
    public DeclarationElementDto save(@Valid @RequestBody DeclarationElementSaveCommand command) {
        return declarationElementService.save(command);
    }

    @Operation(summary = "删除申报要素")
    @PostMapping("declarationElement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        declarationElementService.delete(id);
    }

    @Operation(summary = "根据ID获取申报要素")
    @GetMapping("declarationElement.getById")
    public Optional<DeclarationElementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return declarationElementService.getById(id);
    }

    @Operation(summary = "分页查询申报要素")
    @GetMapping("declarationElement.query")
    public PageResult<DeclarationElementDto> query(
            @Parameter(description = "类型") @RequestParam(required = false) DeclarationElementType type,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return declarationElementService.query(type, keyword, pageable);
    }

    @Operation(summary = "获取款式最新申报要素")
    @GetMapping("declarationElement.getLatestByStyle")
    public Optional<DeclarationElementDto> getLatestByStyle(
            @Parameter(description = "款式ID") @RequestParam Long styleId) {
        return declarationElementService.getLatestByStyle(styleId);
    }

    @Operation(summary = "获取物料最新申报要素")
    @GetMapping("declarationElement.getLatestByMaterial")
    public Optional<DeclarationElementDto> getLatestByMaterial(
            @Parameter(description = "物料ID") @RequestParam Long materialId) {
        return declarationElementService.getLatestByMaterial(materialId);
    }

    @Operation(summary = "构建默认申报要素")
    @GetMapping("declarationElement.buildDefault")
    public String buildDefaultDeclarationElement(
            @Parameter(description = "类型") @RequestParam DeclarationElementType type,
            @Parameter(description = "款式ID") @RequestParam(required = false) Long styleId,
            @Parameter(description = "物料ID") @RequestParam(required = false) Long materialId) {
        return declarationElementService.buildDefaultDeclarationElement(type, styleId, materialId);
    }
}
