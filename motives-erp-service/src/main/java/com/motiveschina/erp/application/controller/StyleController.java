package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.StyleConverter;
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
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "款式管理", description = "款式的管理接口")
@RequiredArgsConstructor
public class StyleController {

    private final StyleService styleService;
    private final StyleConverter styleConverter;

    @Operation(summary = "分页查询")
    @GetMapping("style.query")
    public PageResult<StyleDto> query(@ParameterObject StyleQuery query,
                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = styleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(styleConverter::toDto);
    }

    @Operation(summary = "启用")
    @PostMapping("style.enable")
    public StyleDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        var style = styleService.enable(id);
        return styleConverter.toDto(style);
    }

    @Operation(summary = "禁用")
    @PostMapping("style.disable")
    public StyleDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        var style = styleService.disable(id);
        return styleConverter.toDto(style);
    }
}
