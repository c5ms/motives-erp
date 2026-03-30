package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementV2Dto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.query.ProductionSettlementV2Query;
import com.motiveschina.erp.application.service.ProductionSettlementV2Service;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "加工费结算单管理")
@RequiredArgsConstructor
public class ProductionSettlementV2Controller {

    private final ProductionSettlementV2Service service;

    @Operation(summary = "创建结算单")
    @PostMapping("productionSettlementV2.create")
    public ProductionSettlementV2Dto create(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.create(contractId);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionSettlementV2.getById")
    public Optional<ProductionSettlementV2Dto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionSettlementV2.query")
    public PageResult<ProductionSettlementV2Dto> query(
        @ParameterObject ProductionSettlementV2Query query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询可添加的出货单")
    @GetMapping("productionSettlementV2.listAvailableShipments")
    public List<BulkShipmentDto> listAvailableShipments(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listAvailableShipments(settlementId);
    }

    @Operation(summary = "已绑定的出货单列表")
    @GetMapping("productionSettlementV2.listBoundShipments")
    public List<BulkShipmentDto> listBoundShipments(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listBoundShipments(settlementId);
    }

    @Operation(summary = "添加出货单")
    @PostMapping("productionSettlementV2.addShipment")
    public ProductionSettlementV2Dto addShipment(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.addShipment(settlementId, shipmentId);
    }

    @Operation(summary = "移除出货单")
    @PostMapping("productionSettlementV2.removeShipment")
    public ProductionSettlementV2Dto removeShipment(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.removeShipment(settlementId, shipmentId);
    }

    @Operation(summary = "更新结算信息")
    @PostMapping("productionSettlementV2.updateSettlementInfo")
    public ProductionSettlementV2Dto updateSettlementInfo(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @Parameter(description = "结算单价") @RequestParam BigDecimal settledUnitPrice,
        @Parameter(description = "差异原因") @RequestParam(required = false) String settlementRemark) {
        return service.updateSettlementInfo(settlementId, shipmentId, settledUnitPrice, settlementRemark);
    }

    @Operation(summary = "更新出货单扣补款")
    @PostMapping("productionSettlementV2.updateShipmentFees")
    public ProductionSettlementV2Dto updateShipmentFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @Valid @RequestBody List<ProductionSettlementFeeDto> fees) {
        return service.updateShipmentFees(settlementId, shipmentId, fees);
    }

    @Operation(summary = "选择合同费用")
    @PostMapping("productionSettlementV2.selectContractFees")
    public ProductionSettlementV2Dto selectContractFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<Long> contractFeeIds) {
        return service.selectContractFees(id, contractFeeIds);
    }

    @Operation(summary = "保存结算信息")
    @PostMapping("productionSettlementV2.save")
    public ProductionSettlementV2Dto save(@Valid @RequestBody ProductionSettlementV2Dto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("productionSettlementV2.submit")
    public ProductionSettlementV2Dto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("productionSettlementV2.revoke")
    public ProductionSettlementV2Dto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("productionSettlementV2.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}