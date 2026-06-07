package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.query.MaterialImportQuery;
import com.motiveschina.erp.application.service.MaterialImportService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "物料进口一览")
@RequiredArgsConstructor
public class MaterialImportController {

    private final MaterialImportService service;

    @Operation(summary = "分页查询物料进口明细")
    @GetMapping("materialImport.query")
    public PageResult<MaterialImportDto> query(
        @ParameterObject MaterialImportQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
