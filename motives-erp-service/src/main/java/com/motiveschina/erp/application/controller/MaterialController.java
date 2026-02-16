package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.application.service.MaterialService;
import com.motiveschina.erp.domain.sys.material.MaterialRepository;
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
import java.util.Optional;

@RestController
@Tag(name = "物料管理", description = "物料的管理接口")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;
    private final MaterialConverter materialConverter;
    private final MaterialRepository materialRepository;

    @Operation(summary = "保存")
    @PostMapping("material.save")
    public MaterialDto save(@Valid @RequestBody MaterialDto dto) {
        var material = materialService.save(dto);
        return materialConverter.toDto(material);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("material.getById")
    public Optional<MaterialDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialRepository.findById(id).map(materialConverter::toDto);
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
                                         @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialConverter::toDto);
    }

    @Operation(summary = "相似物料列表（登记单防重复，不分页）")
    @GetMapping("material.listSimilar")
    public List<MaterialDto> listSimilar(
        @Parameter(description = "供应商ID") @RequestParam(required = false) Long supplierId,
        @Parameter(description = "供应商品号，支持模糊") @RequestParam(required = false) String supplierArticle,
        @Parameter(description = "客户品号，支持模糊") @RequestParam(required = false) String customerArticle,
        @Parameter(description = "我司品号，支持模糊") @RequestParam(required = false) String internalArticle) {
        var list = materialService.listSimilar(supplierId, supplierArticle, customerArticle, internalArticle);
        return list.stream().map(materialConverter::toDto).toList();
    }

}

