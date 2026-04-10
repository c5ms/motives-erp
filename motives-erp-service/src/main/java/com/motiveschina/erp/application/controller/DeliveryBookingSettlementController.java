package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddCustomFeeCommand;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingSettlementFeeDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingSettlementQuery;
import com.motiveschina.erp.application.service.DeliveryBookingSettlementService;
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

@RestController
@Tag(name = "船务费结算单管理")
@RequiredArgsConstructor
public class DeliveryBookingSettlementController {

    private final DeliveryBookingSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("deliveryBookingSettlement.create")
    public DeliveryBookingSettlementDto create(
        @Parameter(description = "出运订舱ID") @RequestParam Long deliveryBookingId,
        @Parameter(description = "付款方ID（公司抬头）") @RequestParam Long payerId,
        @Parameter(description = "收款方ID（货代）") @RequestParam Long payeeId,
        @Parameter(description = "币种") @RequestParam String currency) {
        return service.create(deliveryBookingId, payerId, payeeId, currency);
    }

    @Operation(summary = "查询可添加的费用")
    @GetMapping("deliveryBookingSettlement.availableFees")
    public List<DeliveryBookingFeeDto> availableFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.availableFees(settlementId);
    }

    @Operation(summary = "添加费用明细")
    @PostMapping("deliveryBookingSettlement.addFees")
    public DeliveryBookingSettlementDto addFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @RequestBody List<Long> feeIds) {
        return service.addFees(settlementId, feeIds);
    }

    @Operation(summary = "移除费用明细")
    @PostMapping("deliveryBookingSettlement.removeFee")
    public DeliveryBookingSettlementDto removeFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用ID") @RequestParam Long feeId) {
        return service.removeFee(settlementId, feeId);
    }

    @Operation(summary = "添加自定义费用")
    @PostMapping("deliveryBookingSettlement.addCustomFee")
    public DeliveryBookingSettlementDto addCustomFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Valid @RequestBody AddCustomFeeCommand command) {
        return service.addCustomFee(settlementId, command);
    }

    @Operation(summary = "更新费用明细")
    @PostMapping("deliveryBookingSettlement.updateFee")
    public DeliveryBookingSettlementDto updateFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用ID") @RequestParam Long feeId,
        @Valid @RequestBody DeliveryBookingSettlementFeeDto feeDto) {
        return service.updateFee(settlementId, feeId, feeDto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("deliveryBookingSettlement.getById")
    public DeliveryBookingSettlementDto getById(
        @Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("deliveryBookingSettlement.query")
    public PageResult<DeliveryBookingSettlementDto> query(
        @ParameterObject DeliveryBookingSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("deliveryBookingSettlement.save")
    public DeliveryBookingSettlementDto save(@Valid @RequestBody DeliveryBookingSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("deliveryBookingSettlement.submit")
    public DeliveryBookingSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("deliveryBookingSettlement.revoke")
    public DeliveryBookingSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("deliveryBookingSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}