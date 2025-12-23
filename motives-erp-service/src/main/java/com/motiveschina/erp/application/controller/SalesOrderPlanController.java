package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPlanConverter;
import com.motiveschina.erp.application.converter.MaterialPlanConverterV2;
import com.motiveschina.erp.application.converter.SalesOrderConverter;
import com.motiveschina.erp.application.converter.SalesOrderPlanConverter;
import com.motiveschina.erp.application.converter.SalesOrderMaterialConverter;
import com.motiveschina.erp.application.model.dto.MaterialPlanDto;
import com.motiveschina.erp.application.model.dto.MaterialPlanDtoV2;
import com.motiveschina.erp.application.model.dto.SalesOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderPlanDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.SalesOrderPlanQuery;
import com.motiveschina.erp.application.service.SalesOrderPlanService;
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
public class SalesOrderPlanController {

    private final SalesOrderPlanService salesOrderPlanService;
    private final SalesOrderConverter salesOrderConverter;
    private final SalesOrderPlanConverter salesOrderPlanConverter;
    private final SalesOrderMaterialConverter salesOrderMaterialConverter;
    private final MaterialPlanConverter materialPlanConverter;
    private final MaterialPlanConverterV2 materialPlanConverterV2;

    @Operation(summary = "保存")
    @PostMapping("salesOrderPlan.save")
    public SalesOrderPlanDto save(@Valid @RequestBody SalesOrderPlanDto dto) {
        var plan = salesOrderPlanService.save(dto);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("salesOrderPlan.getById")
    public Optional<SalesOrderPlanDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return salesOrderPlanConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("salesOrderPlan.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        salesOrderPlanService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("salesOrderPlan.query")
    public PageResult<SalesOrderPlanDto> query(@ParameterObject SalesOrderPlanQuery query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = salesOrderPlanService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(salesOrderPlanConverter::toDto);
    }

    @Operation(summary = "添加订单")
    @PostMapping("salesOrderPlan.addOrders")
    public SalesOrderPlanDto addOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                       @RequestBody List<Long> orderIds) {
        var plan = salesOrderPlanService.addOrders(planId, orderIds);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "移除订单")
    @PostMapping("salesOrderPlan.removeOrders")
    public SalesOrderPlanDto removeOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                          @RequestBody List<Long> orderIds) {
        var plan = salesOrderPlanService.removeOrders(planId, orderIds);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("salesOrderPlan.listAvailableOrders")
    public List<SalesOrderDto> listAvailableOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return salesOrderPlanService.listAvailableOrders(planId)
            .stream()
            .map(salesOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("salesOrderPlan.listBoundOrders")
    public List<SalesOrderDto> listBoundOrders(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return salesOrderPlanService.listBoundOrders(planId)
            .stream()
            .map(salesOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "提交")
    @PostMapping("salesOrderPlan.submit")
    public SalesOrderPlanDto submit(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = salesOrderPlanService.submit(planId);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "关闭")
    @PostMapping("salesOrderPlan.close")
    public SalesOrderPlanDto close(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = salesOrderPlanService.close(planId);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "重新开启")
    @PostMapping("salesOrderPlan.reopen")
    public SalesOrderPlanDto reopen(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        var plan = salesOrderPlanService.reopen(planId);
        return salesOrderPlanConverter.toDto(plan);
    }

    @Operation(summary = "保存物料")
    @PostMapping("salesOrderPlan.saveMaterials")
    public List<SalesOrderMaterialDto> saveMaterials(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                                                     @Valid @RequestBody List<SalesOrderMaterialDto> materialDtos) {
        var materials = salesOrderPlanService.saveMaterials(planId, materialDtos);
        return materials.stream()
            .map(salesOrderMaterialConverter::toDto)
            .toList();
    }

    @Operation(summary = "删除物料")
    @PostMapping("salesOrderPlan.deleteMaterials")
    public void deleteMaterials(@RequestBody List<Long> materialIds) {
        salesOrderPlanService.deleteMaterials(materialIds);
    }

    @Operation(summary = "提交物料")
    @PostMapping("salesOrderPlan.submitMaterial")
    public SalesOrderMaterialDto submitMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = salesOrderPlanService.submitMaterial(materialId);
        return salesOrderMaterialConverter.toDto(material);
    }

    @Operation(summary = "撤销物料")
    @PostMapping("salesOrderPlan.revokeMaterial")
    public SalesOrderMaterialDto revokeMaterial(@Parameter(description = "物料ID") @RequestParam Long materialId) {
        var material = salesOrderPlanService.revokeMaterial(materialId);
        return salesOrderMaterialConverter.toDto(material);
    }

    @Operation(summary = "保存订单预算")
    @PostMapping("salesOrderPlan.saveBudgets")
    public void saveBudgets(@Parameter(description = "执行计划ID") @RequestParam Long planId,
                            @Valid @RequestBody List<com.motiveschina.erp.application.model.command.BudgetSaveCommand> commands) {
        salesOrderPlanService.saveBudgets(planId, commands);
    }

    @Operation(summary = "提交订单预算")
    @PostMapping("salesOrderPlan.submitBudgets")
    public void submitBudgets(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        salesOrderPlanService.submitBudgets(planId);
    }

    @Operation(summary = "提交物料需求")
    @PostMapping("salesOrderPlan.submitMaterialPlan")
    public void submitMaterialPlan(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        salesOrderPlanService.submitMaterialPlan(planId);
    }

    @Operation(summary = "列出物料计划")
    @GetMapping("salesOrderPlan.listMaterialPlan")
    public List<MaterialPlanDto> listMaterialPlan(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return salesOrderPlanService.listMaterialPlan(planId)
            .stream()
            .map(materialPlanConverter::toPlanDto)
            .toList();
    }

    @Operation(summary = "列出物料计划V2")
    @GetMapping("salesOrderPlan.listMaterialPlanV2")
    public List<MaterialPlanDtoV2> listMaterialPlanV2(@Parameter(description = "执行计划ID") @RequestParam Long planId) {
        return salesOrderPlanService.listMaterialPlanV2(planId)
            .stream()
            .map(materialPlanConverterV2::toDto)
            .toList();
    }

}
