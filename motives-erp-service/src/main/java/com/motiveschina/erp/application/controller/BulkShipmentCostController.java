package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentCostConverter;
import com.motiveschina.erp.application.model.dto.BulkMaterialCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostDetailDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryItemDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentCostSummaryQueryResultDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.CurrencyExchangeRateDto;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.query.BulkShipmentCostQuery;
import com.motiveschina.erp.application.model.query.BulkShipmentCostSummaryQuery;
import com.motiveschina.erp.application.model.command.BulkShipmentCostSaveCommand;
import com.motiveschina.erp.application.model.command.BulkShipmentCustomsTaxRateCommand;
import com.motiveschina.erp.application.service.BulkShipmentCostService;
import com.motiveschina.erp.application.service.BulkShipmentCostSummaryService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "走货成本单")
@RestController
@RequiredArgsConstructor
public class BulkShipmentCostController {

    private final BulkShipmentCostService service;
    private final BulkShipmentCostSummaryService summaryService;
    private final BulkShipmentCostConverter converter;

    @Operation(summary = "分页查询")
    @GetMapping("bulkShipmentCost.query")
    public PageResult<BulkShipmentCostDto> query(
            @ParameterObject BulkShipmentCostQuery query,
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "详情查询")
    @GetMapping("bulkShipmentCost.getById")
    public Optional<BulkShipmentCostDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "创建成本单")
    @PostMapping("bulkShipmentCost.create")
    public BulkShipmentCostDto create(
            @Parameter(description = "客户ID") @RequestParam Long customerId,
            @Parameter(description = "款式ID") @RequestParam Long styleId) {
        return service.create(customerId, styleId);
    }

    @Operation(summary = "查询可添加的出货单")
    @GetMapping("bulkShipmentCost.listAvailableShipments")
    public List<BulkShipmentDto> listAvailableShipments(
            @Parameter(description = "客户ID") @RequestParam Long customerId,
            @Parameter(description = "款式ID") @RequestParam Long styleId) {
        return service.listAvailableShipments(customerId, styleId);
    }

    @Operation(summary = "查询已绑定的出货单")
    @GetMapping("bulkShipmentCost.listBoundShipments")
    public List<BulkShipmentDto> listBoundShipments(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return service.listBoundShipments(costId);
    }

    @Operation(summary = "查询物料成本明细")
    @GetMapping("bulkShipmentCost.listMaterialCosts")
    public List<BulkMaterialCostDto> listMaterialCosts(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return service.listMaterialCosts(costId);
    }

    @Operation(summary = "查询出运费用明细")
    @GetMapping("bulkShipmentCost.listShippingCostDetails")
    public List<BulkShipmentCostDetailDto> listShippingCostDetails(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return service.listShippingCostDetails(costId);
    }

    @Operation(summary = "查询可关联的费用登记")
    @GetMapping("bulkShipmentCost.listAvailableOtherFees")
    public List<OtherFeeSimpleDto> listAvailableOtherFees(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return service.listAvailableOtherFees(costId);
    }

    @Operation(summary = "关联费用登记")
    @PostMapping("bulkShipmentCost.linkOtherFee")
    public BulkShipmentCostDto linkOtherFee(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.linkOtherFee(costId, otherFeeId);
    }

    @Operation(summary = "移除关联费用登记")
    @PostMapping("bulkShipmentCost.unlinkOtherFee")
    public BulkShipmentCostDto unlinkOtherFee(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.unlinkOtherFee(costId, otherFeeId);
    }

    @Operation(summary = "添加出货单")
    @PostMapping("bulkShipmentCost.addShipments")
    public BulkShipmentCostDto addShipments(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @RequestBody List<Long> shipmentIds) {
        return service.addShipments(costId, shipmentIds);
    }

    @Operation(summary = "移除出货单")
    @PostMapping("bulkShipmentCost.removeShipment")
    public BulkShipmentCostDto removeShipment(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.removeShipment(costId, shipmentId);
    }

    @Operation(summary = "提交")
    @PostMapping("bulkShipmentCost.submit")
    public BulkShipmentCostDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("bulkShipmentCost.revoke")
    public BulkShipmentCostDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @DeleteMapping("bulkShipmentCost.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "保存成本项")
    @PostMapping("bulkShipmentCost.save")
    public BulkShipmentCostDto save(@RequestBody BulkShipmentCostSaveCommand command) {
        return service.updateCosts(command);
    }

    @Operation(summary = "重新计算")
    @PostMapping("bulkShipmentCost.recalculate")
    public BulkShipmentCostDto recalculate(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return service.recalculate(costId);
    }

    @Operation(summary = "更新汇率")
    @PostMapping("bulkShipmentCost.updateExchangeRates")
    public BulkShipmentCostDto updateExchangeRates(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @RequestBody List<CurrencyExchangeRateDto> rates) {
        return service.updateExchangeRates(costId, rates.stream()
            .map(dto -> {
                var er = new com.motiveschina.erp.domain.bulk.cost.CurrencyExchangeRate();
                er.setCurrency(dto.getCurrency());
                er.setRate(dto.getRate());
                return er;
            })
            .toList());
    }

    @Operation(summary = "更新出货单报关税率")
    @PostMapping("bulkShipmentCost.updateCustomsTaxRates")
    public BulkShipmentCostDto updateCustomsTaxRates(
            @Parameter(description = "成本单ID") @RequestParam Long costId,
            @RequestBody List<BulkShipmentCustomsTaxRateCommand> commands) {
        return service.updateCustomsTaxRates(costId, commands);
    }

    @Operation(summary = "查询成本汇总明细")
    @GetMapping("bulkShipmentCost.getSummaryItems")
    public List<BulkShipmentCostSummaryItemDto> getSummaryItems(@Parameter(description = "成本单ID") @RequestParam Long costId) {
        return summaryService.getItemsByCostId(costId);
    }

    @Operation(summary = "查询成本明细统计报表")
    @GetMapping("bulkShipmentCostSummary.query")
    public BulkShipmentCostSummaryQueryResultDto querySummary(
            @ParameterObject BulkShipmentCostSummaryQuery query,
            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return summaryService.query(query, pageable);
    }
}
