package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseScheduleQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseScheduleService;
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
public class MaterialPurchaseScheduleController {

    private final MaterialPurchaseScheduleService materialPurchaseScheduleService;

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseSchedule.query")
    public PageResult<MaterialPurchaseScheduleDto> query(@ParameterObject MaterialPurchaseScheduleQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存满足计划")
    @PostMapping("materialPurchaseSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public MaterialPurchaseScheduleDto saveSchedule(@Parameter(description = "物料需求ID") @RequestParam Long planId,
                                            @Valid @RequestBody MaterialPurchaseScheduleDto dto) {
        return materialPurchaseScheduleService.save(planId, dto);
    }

    @Operation(summary = "删除满足计划")
    @PostMapping("materialPurchaseSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "采购计划ID") @RequestParam Long id) {
        materialPurchaseScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "根据物料需求ID查询采购计划列表")
    @GetMapping("materialPurchaseSchedule.listByPlanId")
    public List<MaterialPurchaseScheduleDto> listByPlanId(@Parameter(description = "物料需求ID") @RequestParam Long planId) {
        return materialPurchaseScheduleService.listByPlanId(planId);
    }

}
