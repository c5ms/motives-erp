package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.ShipmentAmountBatchUpdateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementFeeDto;
import com.motiveschina.erp.application.model.query.TariffSettlementQuery;
import com.motiveschina.erp.application.service.TariffSettlementService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "关税结算单管理")
@RequiredArgsConstructor
public class TariffSettlementController {

    private final TariffSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("tariffSettlement.create")
    public TariffSettlementDto create(
        @Parameter(description = "客户ID") @RequestParam Long customerId,
        @Parameter(description = "币种") @RequestParam String currency,
        @Parameter(description = "往来账户ID") @RequestParam Long companyId,
        @Parameter(description = "货代ID") @RequestParam Long payeeId) {
        return service.create(customerId, currency, companyId, payeeId);
    }

    @Operation(summary = "保存结算单信息")
    @PostMapping("tariffSettlement.save")
    public TariffSettlementDto save(@RequestBody TariffSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("tariffSettlement.getById")
    public Optional<TariffSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(service.getById(id));
    }

    @Operation(summary = "分页查询")
    @GetMapping("tariffSettlement.query")
    public PageResult<TariffSettlementDto> query(
        @ParameterObject TariffSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("tariffSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "获取可添加的出货单列表")
    @GetMapping("tariffSettlement.listAvailableShipments")
    public List<BulkShipmentDto> listAvailableShipments(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "走货日期开始") @RequestParam(required = false) LocalDate shipDateStart,
        @Parameter(description = "走货日期结束") @RequestParam(required = false) LocalDate shipDateEnd) {
        return service.listAvailableShipments(id, shipDateStart, shipDateEnd);
    }

    @Operation(summary = "获取已绑定的出货单列表")
    @GetMapping("tariffSettlement.listBoundShipments")
    public List<BulkShipmentDto> listBoundShipments(@Parameter(description = "结算单ID") @RequestParam Long id) {
        return service.listBoundShipments(id);
    }

    @Operation(summary = "添加出货单")
    @PostMapping("tariffSettlement.addShipment")
    public TariffSettlementDto addShipment(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.addShipment(id, shipmentId);
    }

    @Operation(summary = "移除出货单")
    @PostMapping("tariffSettlement.removeShipment")
    public TariffSettlementDto removeShipment(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.removeShipment(id, shipmentId);
    }

    @Operation(summary = "更新出货单实际税金")
    @PostMapping("tariffSettlement.updateShipmentAmount")
    public TariffSettlementDto updateShipmentAmount(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @Parameter(description = "实际税金金额") @RequestParam BigDecimal amount) {
        return service.updateShipmentAmount(id, shipmentId, amount);
    }

    @Operation(summary = "获取费用明细列表")
    @GetMapping("tariffSettlement.listFees")
    public List<TariffSettlementFeeDto> listFees(@Parameter(description = "结算单ID") @RequestParam Long id) {
        var dto = service.getById(id);
        return dto != null && dto.getFees() != null ? dto.getFees() : List.of();
    }

    @Operation(summary = "批量更新费用明细")
    @PostMapping("tariffSettlement.updateFees")
    public TariffSettlementDto updateFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<TariffSettlementFeeDto> fees) {
        return service.updateFees(id, fees);
    }

    @Operation(summary = "更新出货单扣补款")
    @PostMapping("tariffSettlement.updateShipmentFees")
    public TariffSettlementDto updateShipmentFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId,
        @RequestBody List<TariffSettlementFeeDto> fees) {
        return service.updateShipmentFees(id, shipmentId, fees);
    }

    @Operation(summary = "批量更新出货单实际税金")
    @PostMapping("tariffSettlement.batchUpdateShipmentAmounts")
    public TariffSettlementDto batchUpdateShipmentAmounts(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody ShipmentAmountBatchUpdateCommand command) {
        return service.batchUpdateShipmentAmounts(id, command);
    }

    @Operation(summary = "批量移除出货单")
    @PostMapping("tariffSettlement.batchRemoveShipments")
    public TariffSettlementDto batchRemoveShipments(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<Long> shipmentIds) {
        return service.batchRemoveShipments(id, shipmentIds);
    }

    @Operation(summary = "提交")
    @PostMapping("tariffSettlement.submit")
    public TariffSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("tariffSettlement.revoke")
    public TariffSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "关联付款申请")
    @PostMapping("tariffSettlement.attachPayment")
    public TariffSettlementDto attachPayment(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.attachPayment(id, paymentRequestId);
    }

    @Operation(summary = "解除付款申请")
    @PostMapping("tariffSettlement.detachPayment")
    public TariffSettlementDto detachPayment(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.detachPayment(id, paymentRequestId);
    }
}