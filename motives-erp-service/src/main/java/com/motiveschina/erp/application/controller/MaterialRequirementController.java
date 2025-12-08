package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialRequirementConverter;
import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.model.query.MaterialRequirementQuery;
import com.motiveschina.erp.application.service.MaterialRequirementService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "物料需求管理", description = "物料需求的管理接口")
@RequiredArgsConstructor
public class MaterialRequirementController {

    private final MaterialRequirementService materialRequirementService;
    private final MaterialRequirementConverter materialRequirementConverter;

    @Operation(summary = "根据执行计划查询物料需求列表")
    @GetMapping("materialRequirement.listByExecution")
    public List<MaterialRequirementDto> listByExecution(@Parameter(description = "执行计划ID") @RequestParam Long executionId) {
        return materialRequirementService.listByExecution(executionId);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialRequirement.query")
    public PageResult<MaterialRequirementDto> query(@ParameterObject MaterialRequirementQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialRequirementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialRequirementConverter::toDto);
    }

    @Operation(summary = "列表查询")
    @GetMapping("materialRequirement.list")
    public List<MaterialRequirementDto> list(@ParameterObject MaterialRequirementQuery query,
                                             @ParameterObject @SortDefault(sort = "id", direction = Direction.DESC) Sort sort) {
        var requirements = materialRequirementService.list(query, sort);
        return requirements.stream().map(materialRequirementConverter::toDto).toList();
    }
}

