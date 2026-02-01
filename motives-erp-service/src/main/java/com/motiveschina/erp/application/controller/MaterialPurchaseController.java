package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "物料采购计划管理", description = "物料采购计划的管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseController {

    private final MaterialPurchaseService materialPurchaseService;
    private final MaterialPurchaseConverter materialPurchaseConverter;

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchase.query")
    public PageResult<MaterialPurchaseDto> query(@ParameterObject MaterialPurchaseQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPurchaseConverter::toDto);
    }

    @Operation(summary = "保存满足计划")
    @PostMapping("materialPurchase.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseDto saveSchedule(@Parameter(description = "物料需求ID") @RequestParam Long planId,
                                            @Valid @RequestBody MaterialPurchaseDto dto) {
        var schedule = materialPurchaseService.saveSchedule(planId, dto);
        return materialPurchaseConverter.toDto(schedule);
    }

    @Operation(summary = "删除满足计划")
    @PostMapping("materialPurchase.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "满足计划ID") @RequestParam Long id) {
        materialPurchaseService.deleteSchedule(id);
    }

    @Operation(summary = "根据物料需求ID查询满足计划列表")
    @GetMapping("materialPurchase.listByPlanId")
    public List<MaterialPurchaseDto> listByPlanId(@Parameter(description = "物料需求ID") @RequestParam Long planId) {
        var schedules = materialPurchaseService.listByPlanId(planId);
        return schedules.stream().map(materialPurchaseConverter::toDto).toList();
    }

}
