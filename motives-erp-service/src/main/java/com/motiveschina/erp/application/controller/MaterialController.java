package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.query.MaterialQuery;
import com.motiveschina.erp.application.service.MaterialService;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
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

    @Operation(summary = "保存")
    @PostMapping("material.save")
    public MaterialDto save(@Valid @RequestBody MaterialDto dto) {
        return materialService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("material.getById")
    public Optional<MaterialDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("material.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("material.submit")
    public MaterialDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("material.enable")
    public MaterialDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return materialService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("material.disable")
    public MaterialDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return materialService.disable(id);
    }

    @Operation(summary = "搜索")
    @GetMapping("material.search")
    public PageResult<MaterialDto> search(
        @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
        @Parameter(description = "物料分类") @RequestParam(required = false) String category,
        @Parameter(description = "供应商ID") @RequestParam(required = false) Long supplierId,
        @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
        @Parameter(description = "物料状态") @RequestParam(required = false) MaterialStatus status,
        @Parameter(description = "物料开发单ID") @RequestParam(required = false) Long materialDevOrderId,
        @Parameter(description = "是否只查询未绑定") @RequestParam(required = false) Boolean unboundOnly,
        @Parameter(description = "是否要求有启用的价格") @RequestParam(required = false) Boolean requireEnabledPrice,
        @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return PageResult.of(List.of(), 0L);
        }
        var result = materialService.search(keyword, category, supplierId, customerId, status, materialDevOrderId, unboundOnly, requireEnabledPrice, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "分页查询")
    @GetMapping("material.query")
    public PageResult<MaterialDto> query(@ParameterObject MaterialQuery query,
                                         @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "相似物料列表（登记单防重复，不分页）")
    @GetMapping("material.listSimilar")
    public List<MaterialDto> listSimilar(
        @Parameter(description = "供应商ID") @RequestParam(required = false) Long supplierId,
        @Parameter(description = "供应商品号，支持模糊") @RequestParam(required = false) String supplierArticle,
        @Parameter(description = "客户品号，支持模糊") @RequestParam(required = false) String customerArticle,
        @Parameter(description = "我司品号，支持模糊") @RequestParam(required = false) String internalArticle) {
        return materialService.listSimilar(supplierId, supplierArticle, customerArticle, internalArticle);
    }

    @Operation(summary = "生成我司品号")
    @PostMapping("material.generateInternalArticle")
    public String generateInternalArticle() {
        return materialService.generateInternalArticle();
    }

}
