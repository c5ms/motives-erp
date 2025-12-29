package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkMaterialConverter;
import com.motiveschina.erp.application.converter.BulkPlanConverter;
import com.motiveschina.erp.application.converter.MaterialPlanConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.model.command.BudgetSaveCommand;
import com.motiveschina.erp.application.model.dto.BulkPlanDto;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.BulkMaterialDto;
import com.motiveschina.erp.application.model.query.BulkPlanQuery;
import com.motiveschina.erp.application.service.BulkPlanService;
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
@Tag(name = "订单执行计划管理", description = "订单执行计划的管理接口")
@RequiredArgsConstructor
public class BulkPlanController {

    private final BulkPlanService bulkPlanService;
    private final BulkOrderConverter bulkOrderConverter;
    private final BulkPlanConverter bulkPlanConverter;
    private final BulkMaterialConverter bulkMaterialConverter;
    private final MaterialPlanConverter materialPlanConverter;

    @Operation(summary = "保存")
    @PostMapping("bulkPlan.save")
    public BulkPlanDto save(@Valid @RequestBody BulkPlanDto dto) {
        var plan = bulkPlanService.save(dto);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkPlan.getById")
    public Optional<BulkPlanDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkPlanConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("bulkPlan.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkPlanService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkPlan.query")
    public PageResult<BulkPlanDto> query(@ParameterObject BulkPlanQuery query,
                                         @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(bulkPlanConverter::toDto);
    }

    @Operation(summary = "添加订单")
    @PostMapping("bulkPlan.addOrders")
    public BulkPlanDto addOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                 @RequestBody List<Long> orderIds) {
        var plan = bulkPlanService.addOrders(planId, orderIds);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "移除订单")
    @PostMapping("bulkPlan.removeOrders")
    public BulkPlanDto removeOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                    @RequestBody List<Long> orderIds) {
        var plan = bulkPlanService.removeOrders(planId, orderIds);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("bulkPlan.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return bulkPlanService.listAvailableOrders(planId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("bulkPlan.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return bulkPlanService.listBoundOrders(planId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "提交")
    @PostMapping("bulkPlan.submit")
    public BulkPlanDto submit(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = bulkPlanService.submit(planId);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "关闭")
    @PostMapping("bulkPlan.close")
    public BulkPlanDto close(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = bulkPlanService.close(planId);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "重新开启")
    @PostMapping("bulkPlan.reopen")
    public BulkPlanDto reopen(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = bulkPlanService.reopen(planId);
        return bulkPlanConverter.toDto(plan);
    }

    @Operation(summary = "保存物料")
    @PostMapping("bulkPlan.saveMaterials")
    public List<BulkMaterialDto> saveMaterials(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                               @Valid @RequestBody List<BulkMaterialDto> materialDtos) {
        var materials = bulkPlanService.saveMaterials(planId, materialDtos);
        return materials.stream()
            .map(bulkMaterialConverter::toDto)
            .toList();
    }

    @Operation(summary = "删除物料")
    @PostMapping("bulkPlan.deleteMaterials")
    public void deleteMaterials(@RequestBody List<Long> materialIds) {
        bulkPlanService.deleteMaterials(materialIds);
    }

    @Operation(summary = "提交物料")
    @PostMapping("bulkPlan.submitMaterial")
    public BulkMaterialDto submitMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = bulkPlanService.submitMaterial(materialId);
        return bulkMaterialConverter.toDto(material);
    }

    @Operation(summary = "撤销物料")
    @PostMapping("bulkPlan.revokeMaterial")
    public BulkMaterialDto revokeMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = bulkPlanService.revokeMaterial(materialId);
        return bulkMaterialConverter.toDto(material);
    }

    @Operation(summary = "保存订单预算")
    @PostMapping("bulkPlan.saveBudgets")
    public void saveBudgets(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                            @Valid @RequestBody List<BudgetSaveCommand> commands) {
        bulkPlanService.saveBudgets(planId, commands);
    }

    @Operation(summary = "提交订单预算")
    @PostMapping("bulkPlan.submitBudgets")
    public void submitBudgets(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        bulkPlanService.submitBudgets(planId);
    }

    @Operation(summary = "提交物料需求")
    @PostMapping("bulkPlan.submitMaterialPlan")
    public void submitMaterialPlan(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        bulkPlanService.submitMaterialPlan(planId);
    }

    @Operation(summary = "列出物料计划V2")
    @GetMapping("bulkPlan.listMaterialPlanV2")
    public List<MaterialPlanDto> listMaterialPlanV2(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return bulkPlanService.listMaterialPlan(planId)
            .stream()
            .map(materialPlanConverter::toDto)
            .toList();
    }

}
