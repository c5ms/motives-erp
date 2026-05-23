package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.LogisticsAcceptanceCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.LogisticsAcceptanceDto;
import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.application.model.dto.LogisticsFeeDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.LogisticsAcceptanceQuery;
import com.motiveschina.erp.application.service.LogisticsAcceptanceService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 物流受理单控制器
 *
 * @deprecated 已废弃，请使用 ShipmentOrder 进行物流订舱
 */
@Deprecated
@RestController
@Tag(name = "物流受理单", description = "物流受理单管理接口")
@RequiredArgsConstructor
public class LogisticsAcceptanceController {

    private final LogisticsAcceptanceService logisticsAcceptanceService;

    @Operation(summary = "创建物流受理单")
    @PostMapping("logisticsAcceptance.create")
    public LogisticsAcceptanceDto create(@Valid @RequestBody LogisticsAcceptanceCreateCommand command) {
        return logisticsAcceptanceService.create(command);
    }

    @Operation(summary = "保存物流受理单基本信息")
    @PostMapping("logisticsAcceptance.save")
    public LogisticsAcceptanceDto save(@Valid @RequestBody LogisticsAcceptanceDto dto) {
        return logisticsAcceptanceService.save(dto);
    }

    @Operation(summary = "根据ID获取物流受理单")
    @GetMapping("logisticsAcceptance.getById")
    public java.util.Optional<LogisticsAcceptanceDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return logisticsAcceptanceService.getById(id);
    }

    @Operation(summary = "分页查询物流受理单")
    @GetMapping("logisticsAcceptance.query")
    public PageResult<LogisticsAcceptanceDto> query(@ParameterObject LogisticsAcceptanceQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = logisticsAcceptanceService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "提交物流受理单")
    @PostMapping("logisticsAcceptance.submit")
    public LogisticsAcceptanceDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return logisticsAcceptanceService.submit(id);
    }

    @Operation(summary = "撤销物流受理单")
    @PostMapping("logisticsAcceptance.revoke")
    public LogisticsAcceptanceDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return logisticsAcceptanceService.revoke(id);
    }

    @Operation(summary = "删除物流受理单")
    @PostMapping("logisticsAcceptance.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        logisticsAcceptanceService.delete(id);
    }

    @Operation(summary = "添加出口单")
    @PostMapping("logisticsAcceptance.addExportOrders")
    public LogisticsAcceptanceDto addExportOrders(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId,
                                                  @RequestBody List<Long> exportOrderIds) {
        return logisticsAcceptanceService.addExportOrders(acceptanceId, exportOrderIds);
    }

    @Operation(summary = "移除出口单")
    @PostMapping("logisticsAcceptance.removeExportOrders")
    public LogisticsAcceptanceDto removeExportOrders(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId,
                                                     @RequestBody List<Long> orderIds) {
        return logisticsAcceptanceService.removeExportOrders(acceptanceId, orderIds);
    }

    @Operation(summary = "已关联的出口单列表")
    @GetMapping("logisticsAcceptance.listBoundExportOrders")
    public List<ExportOrderDto> listBoundExportOrders(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listBoundExportOrders(acceptanceId);
    }

    @Operation(summary = "可添加的出口单列表")
    @GetMapping("logisticsAcceptance.listAvailableExportOrders")
    public List<ExportOrderDto> listAvailableExportOrders(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listAvailableExportOrders(acceptanceId);
    }

    @Operation(summary = "物流受理单下的大货出运列表")
    @GetMapping("logisticsAcceptance.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listBulkShipments(acceptanceId);
    }

    @Operation(summary = "物流受理单下的物料出运列表")
    @GetMapping("logisticsAcceptance.listMaterialShipments")
    public List<MaterialShipmentDto> listMaterialShipments(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listMaterialShipments(acceptanceId);
    }

    @Operation(summary = "更新物流受理单运输成本预计")
    @PostMapping("logisticsAcceptance.updateFees")
    public LogisticsAcceptanceDto updateFees(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId,
                                         @RequestBody List<LogisticsFeeDto> fees) {
        return logisticsAcceptanceService.updateFees(acceptanceId, fees);
    }

    @Operation(summary = "标记物料出运到仓情况")
    @PostMapping("logisticsAcceptance.markMaterialShipmentStocked")
    public void markMaterialShipmentStocked(@Parameter(description = "物料出运 ID") @RequestParam Long materialShipmentId,
                                            @RequestParam Boolean isStocked) {
        logisticsAcceptanceService.markMaterialShipmentStocked(materialShipmentId, isStocked);
    }

    @Operation(summary = "计算运输成本分摊")
    @PostMapping("logisticsAcceptance.allocateShippingCost")
    public LogisticsAcceptanceDto allocateShippingCost(@Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.allocateShippingCost(acceptanceId);
    }

    @Operation(summary = "查询运输成本分摊明细")
    @GetMapping("logisticsAcceptance.listFeeAllocations")
    public List<LogisticsFeeAllocationDto> listFeeAllocations(
        @Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listFeeAllocations(acceptanceId);
    }

    @Operation(summary = "查询出货单运输成本分摊明细")
    @GetMapping("logisticsAcceptance.listShipmentFeeAllocations")
    public List<LogisticsFeeAllocationDto> listShipmentFeeAllocations(
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return logisticsAcceptanceService.listShipmentFeeAllocations(shipmentId);
    }

    @Operation(summary = "查询物流受理单下所有出货单的运输成本分摊明细")
    @GetMapping("logisticsAcceptance.listShipmentFeeAllocationsByAcceptance")
    public Map<Long, List<LogisticsFeeAllocationDto>> listShipmentFeeAllocationsByAcceptance(
        @Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listShipmentFeeAllocationsByAcceptance(acceptanceId);
    }

    @Operation(summary = "查询物料出运运输成本分摊明细")
    @GetMapping("logisticsAcceptance.listMaterialShipmentFeeAllocations")
    public List<LogisticsFeeAllocationDto> listMaterialShipmentFeeAllocations(
        @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return logisticsAcceptanceService.listMaterialShipmentFeeAllocations(materialShipmentId);
    }

    @Operation(summary = "查询物流受理单下所有物料出运的运输成本分摊明细")
    @GetMapping("logisticsAcceptance.listMaterialShipmentFeeAllocationsByAcceptance")
    public Map<Long, List<LogisticsFeeAllocationDto>> listMaterialShipmentFeeAllocationsByAcceptance(
        @Parameter(description = "物流受理单ID") @RequestParam Long acceptanceId) {
        return logisticsAcceptanceService.listMaterialShipmentFeeAllocationsByAcceptance(acceptanceId);
    }
}
