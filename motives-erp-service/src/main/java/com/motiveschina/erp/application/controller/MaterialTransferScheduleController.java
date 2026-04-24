package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.MaterialTransferScheduleQuery;
import com.motiveschina.erp.application.service.MaterialTransferScheduleService;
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
@Tag(name = "物料调拨计划管理", description = "物料调拨计划的管理接口")
@RequiredArgsConstructor
public class MaterialTransferScheduleController {

    private final MaterialTransferScheduleService materialTransferScheduleService;

    @Operation(summary = "分页查询")
    @GetMapping("materialTransferSchedule.query")
    public PageResult<MaterialTransferScheduleDto> query(@ParameterObject MaterialTransferScheduleQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialTransferScheduleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据物料需求ID查询调拨列表")
    @GetMapping("materialTransferSchedule.listByPlanId")
    public List<MaterialTransferScheduleDto> listByPlanId(@Parameter(description = "物料需求ID") @RequestParam Long planId) {
        return materialTransferScheduleService.listByPlanId(planId);
    }

    @Operation(summary = "保存调拨计划")
    @PostMapping("materialTransferSchedule.saveSchedule")
    @Transactional(rollbackFor = Exception.class)
    public MaterialTransferScheduleDto saveSchedule(@Parameter(description = "物料需求ID") @RequestParam Long planId,
                                            @Valid @RequestBody MaterialTransferScheduleDto dto) {
        return materialTransferScheduleService.saveSchedule(planId, dto);
    }

    @Operation(summary = "删除调拨计划")
    @PostMapping("materialTransferSchedule.deleteSchedule")
    @Transactional(rollbackFor = Exception.class)
    public void deleteSchedule(@Parameter(description = "调拨计划ID") @RequestParam Long id) {
        materialTransferScheduleService.deleteSchedule(id);
    }

    @Operation(summary = "查询可用于调拨单的计划（未关联调拨单的计划）")
    @GetMapping("materialTransferSchedule.queryAvailableForTransferOrder")
    public PageResult<MaterialTransferScheduleDto> queryAvailableForTransferOrder(@ParameterObject MaterialTransferScheduleQuery query,
                                                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialTransferScheduleService.queryAvailableForTransferOrder(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询调拨计划可关联的产线物料需求")
    @GetMapping("materialTransferSchedule.queryAvailableProductionMaterialRequests")
    public List<ProductionMaterialRequestDto> queryAvailableProductionMaterialRequests(
        @Parameter(description = "调拨计划ID") @RequestParam Long scheduleId) {
        return materialTransferScheduleService.queryAvailableProductionMaterialRequests(scheduleId);
    }

    @Operation(summary = "查询调拨计划可分配的产线物料需求（分配产线时使用）")
    @GetMapping("materialTransferSchedule.queryAvailableForAllocation")
    public List<ProductionMaterialRequestDto> queryAvailableForAllocation(@Parameter(description = "调拨计划ID") @RequestParam Long scheduleId) {
        return materialTransferScheduleService.queryAvailableForAllocation(scheduleId);
    }

    @Operation(summary = "更新调拨计划的产线物料需求")
    @PostMapping("materialTransferSchedule.updateProductionMaterialRequest")
    public MaterialTransferScheduleDto updateProductionMaterialRequest(
        @Parameter(description = "调拨计划ID") @RequestParam Long scheduleId,
        @Parameter(description = "产线物料需求ID") @RequestParam Long productionMaterialRequestId) {
        return materialTransferScheduleService.updateProductionMaterialRequest(scheduleId, productionMaterialRequestId);
    }

}
