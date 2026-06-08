package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialExportDto;
import com.motiveschina.erp.application.model.query.MaterialExportQuery;
import com.motiveschina.erp.application.service.MaterialExportService;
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
@Tag(name = "物料出口一览")
@RequiredArgsConstructor
public class MaterialExportController {

    private final MaterialExportService materialExportService;

    @Operation(summary = "分页查询物料出口明细")
    @GetMapping("materialExport.query")
    public PageResult<MaterialExportDto> query(
        @ParameterObject MaterialExportQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialExportService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
