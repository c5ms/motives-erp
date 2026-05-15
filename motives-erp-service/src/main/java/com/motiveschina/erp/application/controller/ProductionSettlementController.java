package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.command.ProductionSettlementAllocateOtherFeeCommand;
import com.motiveschina.erp.application.model.dto.ProductionSettlementFeeDto;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.service.ProductionSettlementService;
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
public class ProductionSettlementController {

    private final ProductionSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("productionSettlement.create")
    public ProductionSettlementDto create(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.create(contractId);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionSettlement.getById")
    public Optional<ProductionSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionSettlement.query")
    public PageResult<ProductionSettlementDto> query(
        @ParameterObject ProductionSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询可添加的出货单")
    @GetMapping("productionSettlement.listAvailableShipments")
    public List<BulkShipmentDto> listAvailableShipments(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listAvailableShipments(settlementId);
    }

    @Operation(summary = "已绑定的出货单列表")
    @GetMapping("productionSettlement.listBoundShipments")
    public List<BulkShipmentDto> listBoundShipments(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listBoundShipments(settlementId);
    }

    @Operation(summary = "添加出货单")
    @PostMapping("productionSettlement.addShipment")
    public ProductionSettlementDto addShipment(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.addShipment(settlementId, shipmentId);
    }

    @Operation(summary = "移除出货单")
    @PostMapping("productionSettlement.removeShipment")
    public ProductionSettlementDto removeShipment(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.removeShipment(settlementId, shipmentId);
    }

    @Operation(summary = "更新结算信息")
    @PostMapping("productionSettlement.updateSettlementInfo")
    public ProductionSettlementDto updateSettlementInfo(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @Parameter(description = "结算单价") @RequestParam BigDecimal settledUnitPrice,
        @Parameter(description = "差异原因") @RequestParam(required = false) String settlementRemark) {
        return service.updateSettlementInfo(settlementId, shipmentId, settledUnitPrice, settlementRemark);
    }

    @Operation(summary = "更新出货单扣补款")
    @PostMapping("productionSettlement.updateShipmentFees")
    public ProductionSettlementDto updateShipmentFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @Valid @RequestBody List<ProductionSettlementFeeDto> fees) {
        return service.updateShipmentFees(settlementId, shipmentId, fees);
    }

    @Operation(summary = "选择合同费用")
    @PostMapping("productionSettlement.selectContractFees")
    public ProductionSettlementDto selectContractFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<Long> contractFeeIds) {
        return service.selectContractFees(id, contractFeeIds);
    }

    @Operation(summary = "保存结算信息")
    @PostMapping("productionSettlement.save")
    public ProductionSettlementDto save(@Valid @RequestBody ProductionSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("productionSettlement.submit")
    public ProductionSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("productionSettlement.revoke")
    public ProductionSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("productionSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "查询可关联费用列表")
    @GetMapping("productionSettlement.listAvailableOtherFees")
    public List<OtherFeeDto> listAvailableOtherFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listAvailableOtherFees(settlementId);
    }

    @Operation(summary = "费用关联加工费结算")
    @PostMapping("productionSettlement.includeOtherFee")
    public ProductionSettlementDto includeOtherFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.includeOtherFee(settlementId, otherFeeId);
    }

    @Operation(summary = "移除费用关联")
    @PostMapping("productionSettlement.removeOtherFee")
    public ProductionSettlementDto removeOtherFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.removeOtherFee(settlementId, otherFeeId);
    }

    @Operation(summary = "分摊费用到出货单")
    @PostMapping("productionSettlement.allocateOtherFee")
    public ProductionSettlementDto allocateOtherFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId,
        @Valid @RequestBody List<ProductionSettlementAllocateOtherFeeCommand.Item> allocations) {
        return service.allocateOtherFee(settlementId, otherFeeId, allocations);
    }
}