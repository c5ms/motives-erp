package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.StyleDto;
import com.motiveschina.erp.application.model.query.StyleQuery;
import com.motiveschina.erp.application.service.StyleService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "款式管理", description = "款式的管理接口")
@RequiredArgsConstructor
public class StyleController {

    private final StyleService styleService;

    @Operation(summary = "根据ID获取")
    @GetMapping("style.getById")
    public Optional<StyleDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return styleService.getById(id);
    }

    @Operation(summary = "搜索")
    @GetMapping("style.search")
    public PageResult<StyleDto> search(
        @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = styleService.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "分页查询")
    @GetMapping("style.query")
    public PageResult<StyleDto> query(
        @ParameterObject StyleQuery query,
        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = styleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("style.save")
    public StyleDto save(@Validated @RequestBody StyleDto dto) {
        return styleService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("style.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        styleService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("style.submit")
    public StyleDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return styleService.submit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("style.enable")
    public StyleDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return styleService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("style.disable")
    public StyleDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return styleService.disable(id);
    }
}
