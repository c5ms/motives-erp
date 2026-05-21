package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddCustomFeeCommand;
import com.motiveschina.erp.application.model.dto.LogisticsFeeDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsSettlementFeeDto;
import com.motiveschina.erp.application.model.query.LogisticsSettlementQuery;
import com.motiveschina.erp.application.service.LogisticsSettlementService;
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
public class LogisticsSettlementController {

    private final LogisticsSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("logisticsSettlement.create")
    public LogisticsSettlementDto create(
        @Parameter(description = "出运订舱ID") @RequestParam Long logisticsAcceptanceId,
        @Parameter(description = "付款方ID（公司抬头）") @RequestParam Long payerId,
        @Parameter(description = "收款方ID（货代）") @RequestParam Long payeeId,
        @Parameter(description = "币种") @RequestParam String currency) {
        return service.create(logisticsAcceptanceId, payerId, payeeId, currency);
    }

    @Operation(summary = "查询可添加的费用")
    @GetMapping("logisticsSettlement.availableFees")
    public List<LogisticsFeeDto> availableFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.availableFees(settlementId);
    }

    @Operation(summary = "添加费用明细")
    @PostMapping("logisticsSettlement.addFees")
    public LogisticsSettlementDto addFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @RequestBody List<Long> feeIds) {
        return service.addFees(settlementId, feeIds);
    }

    @Operation(summary = "移除费用明细")
    @PostMapping("logisticsSettlement.removeFee")
    public LogisticsSettlementDto removeFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用ID") @RequestParam Long feeId) {
        return service.removeFee(settlementId, feeId);
    }

    @Operation(summary = "添加自定义费用")
    @PostMapping("logisticsSettlement.addCustomFee")
    public LogisticsSettlementDto addCustomFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Valid @RequestBody AddCustomFeeCommand command) {
        return service.addCustomFee(settlementId, command);
    }

    @Operation(summary = "更新费用明细")
    @PostMapping("logisticsSettlement.updateFee")
    public LogisticsSettlementDto updateFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用ID") @RequestParam Long feeId,
        @Valid @RequestBody LogisticsSettlementFeeDto feeDto) {
        return service.updateFee(settlementId, feeId, feeDto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("logisticsSettlement.getById")
    public LogisticsSettlementDto getById(
        @Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("logisticsSettlement.query")
    public PageResult<LogisticsSettlementDto> query(
        @ParameterObject LogisticsSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("logisticsSettlement.save")
    public LogisticsSettlementDto save(@Valid @RequestBody LogisticsSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("logisticsSettlement.submit")
    public LogisticsSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("logisticsSettlement.revoke")
    public LogisticsSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("logisticsSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}