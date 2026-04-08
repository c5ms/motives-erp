package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.DeclarationElementTemplateSaveCommand;
import com.motiveschina.erp.application.model.dto.DeclarationElementTemplateDto;
import com.motiveschina.erp.application.service.DeclarationElementTemplateService;
import com.motiveschina.erp.domain.declaration.element.DeclarationElementType;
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
@Tag(name = "申报要素模板", description = "申报要素模板管理接口")
@RequiredArgsConstructor
public class DeclarationElementTemplateController {

    private final DeclarationElementTemplateService declarationElementTemplateService;

    @Operation(summary = "保存申报要素模板")
    @PostMapping("declarationElementTemplate.save")
    public DeclarationElementTemplateDto save(@Valid @RequestBody DeclarationElementTemplateSaveCommand command) {
        return declarationElementTemplateService.save(command);
    }

    @Operation(summary = "删除申报要素模板")
    @PostMapping("declarationElementTemplate.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        declarationElementTemplateService.delete(id);
    }

    @Operation(summary = "根据ID获取申报要素模板")
    @GetMapping("declarationElementTemplate.getById")
    public Optional<DeclarationElementTemplateDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return declarationElementTemplateService.getById(id);
    }

    @Operation(summary = "分页查询申报要素模板")
    @GetMapping("declarationElementTemplate.query")
    public PageResult<DeclarationElementTemplateDto> query(
            @Parameter(description = "类型") @RequestParam(required = false) DeclarationElementType type,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return declarationElementTemplateService.query(type, keyword, pageable);
    }

    @Operation(summary = "获取款式最新申报要素模板")
    @GetMapping("declarationElementTemplate.getLatestByStyle")
    public Optional<DeclarationElementTemplateDto> getLatestByStyle(
            @Parameter(description = "款式ID") @RequestParam Long styleId) {
        return declarationElementTemplateService.getLatestByStyle(styleId);
    }

    @Operation(summary = "获取物料最新申报要素模板")
    @GetMapping("declarationElementTemplate.getLatestByMaterial")
    public Optional<DeclarationElementTemplateDto> getLatestByMaterial(
            @Parameter(description = "物料ID") @RequestParam Long materialId) {
        return declarationElementTemplateService.getLatestByMaterial(materialId);
    }

    @Operation(summary = "构建默认申报要素")
    @GetMapping("declarationElementTemplate.buildDefault")
    public String buildDefaultDeclarationElement(
            @Parameter(description = "类型") @RequestParam DeclarationElementType type,
            @Parameter(description = "款式ID") @RequestParam(required = false) Long styleId,
            @Parameter(description = "物料ID") @RequestParam(required = false) Long materialId) {
        return declarationElementTemplateService.buildDefaultDeclarationElement(type, styleId, materialId);
    }
}
