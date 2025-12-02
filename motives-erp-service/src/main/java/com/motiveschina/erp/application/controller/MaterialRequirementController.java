package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialRequirementDto;
import com.motiveschina.erp.application.service.MaterialRequirementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "物料需求管理", description = "物料需求的管理接口")
@RequiredArgsConstructor
public class MaterialRequirementController {

    private final MaterialRequirementService materialRequirementService;

    @Operation(summary = "根据执行计划查询物料需求列表")
    @GetMapping("materialRequirement.listByExecution")
    public List<MaterialRequirementDto> listByExecution(@Parameter(description = "执行计划ID") @RequestParam Long executionId) {
        return materialRequirementService.listByExecution(executionId);
    }
}

