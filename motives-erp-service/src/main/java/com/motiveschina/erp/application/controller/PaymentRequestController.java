package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.query.PaymentRequestQuery;
import com.motiveschina.erp.application.service.PaymentRequestService;
import com.motiveschina.erp.domain.payment.PaymentRequestBiz;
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
@Tag(name = "付款申请管理")
@RequiredArgsConstructor
public class PaymentRequestController {

    private final PaymentRequestService service;

    @Operation(summary = "创建付款申请")
    @PostMapping("paymentRequest.create")
    public PaymentRequestDto create(
        @Parameter(description = "业务类型") @RequestParam PaymentRequestBiz biz,
        @Parameter(description = "付款方ID") @RequestParam Long companyId,
        @Parameter(description = "收款方ID") @RequestParam Long payeeId,
        @Parameter(description = "币种") @RequestParam String currency,
        @Parameter(description = "付款方式") @RequestParam String paymentMethod) {
        return service.create(biz, companyId, payeeId, currency, paymentMethod);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("paymentRequest.getById")
    public Optional<PaymentRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("paymentRequest.query")
    public PageResult<PaymentRequestDto> query(
        @ParameterObject PaymentRequestQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询可添加的采购费结算单")
    @GetMapping("paymentRequest.listAvailableMaterialSettlements")
    public List<MaterialPurchaseSettlementDto> listAvailableMaterialSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableMaterialSettlements(paymentRequestId);
    }

    @Operation(summary = "查询可添加的加工费结算单")
    @GetMapping("paymentRequest.listAvailableProductionSettlements")
    public List<ProductionSettlementDto> listAvailableProductionSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableProductionSettlements(paymentRequestId);
    }

    @Operation(summary = "添加采购费结算单")
    @PostMapping("paymentRequest.addMaterialSettlement")
    public PaymentRequestDto addMaterialSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.addMaterialSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "添加加工费结算单")
    @PostMapping("paymentRequest.addProductionSettlement")
    public PaymentRequestDto addProductionSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.addProductionSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "移除采购费结算单")
    @PostMapping("paymentRequest.removeMaterialSettlement")
    public PaymentRequestDto removeMaterialSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.removeMaterialSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "移除加工费结算单")
    @PostMapping("paymentRequest.removeProductionSettlement")
    public PaymentRequestDto removeProductionSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.removeProductionSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "保存")
    @PostMapping("paymentRequest.save")
    public PaymentRequestDto save(@Valid @RequestBody PaymentRequestDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("paymentRequest.submit")
    public PaymentRequestDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "确认付款")
    @PostMapping("paymentRequest.confirmPayment")
    public PaymentRequestDto confirmPayment(@Parameter(description = "ID") @RequestParam Long id) {
        return service.confirmPayment(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("paymentRequest.revoke")
    public PaymentRequestDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("paymentRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}