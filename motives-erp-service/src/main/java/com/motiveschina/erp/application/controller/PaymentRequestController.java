package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.LogisticsSettlementDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDeptDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.OtherFeeSimpleDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationSimpleDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestAdvanceOffsetSaveItem;
import com.motiveschina.erp.application.model.dto.PaymentRequestContractAdvanceGroupDto;
import com.motiveschina.erp.application.model.dto.PaymentRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionSettlementDto;
import com.motiveschina.erp.application.model.dto.TariffSettlementDto;
import com.motiveschina.erp.application.model.query.PaymentRequestQuery;
import com.motiveschina.erp.application.model.vo.PurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.ProductionContractVo;
import com.motiveschina.erp.application.service.PaymentRequestService;
import com.motiveschina.erp.domain.financial.payment.PaymentRequestBiz;
import com.motiveschina.erp.domain.core.model.PayeeType;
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
        @Parameter(description = "付款方式") @RequestParam String paymentMethod,
        @Parameter(description = "收款方类型(OTHER_FEE专用)") @RequestParam(required = false) PayeeType payeeType) {
        return service.create(biz, companyId, payeeId, currency, paymentMethod, payeeType);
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
    public List<PurchaseSettlementDto> listAvailableMaterialSettlements(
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

    @Operation(summary = "批量添加采购费结算单")
    @PostMapping("paymentRequest.addMaterialSettlements")
    public PaymentRequestDto addMaterialSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID列表") @RequestBody List<Long> settlementIds) {
        return service.addMaterialSettlements(paymentRequestId, settlementIds);
    }

    @Operation(summary = "添加加工费结算单")
    @PostMapping("paymentRequest.addProductionSettlement")
    public PaymentRequestDto addProductionSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.addProductionSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "批量添加加工费结算单")
    @PostMapping("paymentRequest.addProductionSettlements")
    public PaymentRequestDto addProductionSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID列表") @RequestBody List<Long> settlementIds) {
        return service.addProductionSettlements(paymentRequestId, settlementIds);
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

    @Operation(summary = "创建预付款申请")
    @PostMapping("paymentRequest.createAdvancePayment")
    public PaymentRequestDto createAdvancePayment(
        @Parameter(description = "业务类型") @RequestParam PaymentRequestBiz biz,
        @Parameter(description = "合同ID") @RequestParam Long contractId,
        @Parameter(description = "预付款金额") @RequestParam BigDecimal amount) {
        return service.createAdvancePayment(biz, contractId, amount);
    }

    @Operation(summary = "查询可用的采购单（预付款）")
    @GetMapping("paymentRequest.listAvailableContractsForPurchaseAdvance")
    public List<PurchaseOrderVo> listAvailableContractsForPurchaseAdvance() {
        return service.listAvailableContractsForPurchaseAdvance();
    }

    @Operation(summary = "查询可用的加工合同（预付款）")
    @GetMapping("paymentRequest.listAvailableContractsForProductionAdvance")
    public List<ProductionContractVo> listAvailableContractsForProductionAdvance() {
        return service.listAvailableContractsForProductionAdvance();
    }

    @Operation(summary = "按结算合同分组：结算金额与可抵扣预付款")
    @GetMapping("paymentRequest.listContractAdvanceGroups")
    public List<PaymentRequestContractAdvanceGroupDto> listContractAdvanceGroups(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listContractAdvanceGroups(paymentRequestId);
    }

    @Operation(summary = "保存预付款抵扣分配")
    @PostMapping("paymentRequest.saveAdvanceOffsets")
    public PaymentRequestDto saveAdvanceOffsets(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @RequestBody List<PaymentRequestAdvanceOffsetSaveItem> items) {
        return service.saveAdvanceOffsets(paymentRequestId, items);
    }

    @Operation(summary = "按已付预付款自动分配抵扣")
    @PostMapping("paymentRequest.autoAllocateAdvanceOffsets")
    public PaymentRequestDto autoAllocateAdvanceOffsets(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.autoAllocateAdvanceOffsets(paymentRequestId);
    }

    @Operation(summary = "查询可添加的物流部门费用")
    @GetMapping("paymentRequest.listAvailableLogisticsDeptFees")
    public List<LogisticsBillRequestDeptDto> listAvailableLogisticsDeptFees(
        @Parameter(description = "付款方公司ID") @RequestParam Long companyId,
        @Parameter(description = "货代ID") @RequestParam(required = false) Long forwarderId,
        @Parameter(description = "币种") @RequestParam(required = false) String currency) {
        return service.listAvailableLogisticsDeptFees(companyId, forwarderId, currency);
    }

    @Operation(summary = "添加物流部门费用")
    @PostMapping("paymentRequest.addLogisticsDeptFee")
    public PaymentRequestDto addLogisticsDeptFee(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "部门费用ID") @RequestParam Long deptFeeId) {
        return service.addLogisticsDeptFee(paymentRequestId, deptFeeId);
    }

    @Operation(summary = "移除物流部门费用")
    @PostMapping("paymentRequest.removeLogisticsDeptFee")
    public PaymentRequestDto removeLogisticsDeptFee(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "部门费用ID") @RequestParam Long deptFeeId) {
        return service.removeLogisticsDeptFee(paymentRequestId, deptFeeId);
    }

    @Operation(summary = "查询可添加的费用登记")
    @GetMapping("paymentRequest.listAvailableOtherFees")
    public List<OtherFeeSimpleDto> listAvailableOtherFees(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableOtherFees(paymentRequestId);
    }

    @Operation(summary = "添加费用登记")
    @PostMapping("paymentRequest.addOtherFee")
    public PaymentRequestDto addOtherFee(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.addOtherFee(paymentRequestId, otherFeeId);
    }

    @Operation(summary = "移除费用登记")
    @PostMapping("paymentRequest.removeOtherFee")
    public PaymentRequestDto removeOtherFee(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.removeOtherFee(paymentRequestId, otherFeeId);
    }

    @Operation(summary = "查询可添加的船务费结算单")
    @GetMapping("paymentRequest.listAvailableLogisticsSettlements")
    public List<LogisticsSettlementDto> listAvailableLogisticsSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableLogisticsSettlements(paymentRequestId);
    }

    @Operation(summary = "添加船务费结算单")
    @PostMapping("paymentRequest.addLogisticsSettlement")
    public PaymentRequestDto addLogisticsSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.addLogisticsSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "批量添加船务费结算单")
    @PostMapping("paymentRequest.addLogisticsSettlements")
    public PaymentRequestDto addLogisticsSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID列表") @RequestBody List<Long> settlementIds) {
        return service.addLogisticsSettlements(paymentRequestId, settlementIds);
    }

    @Operation(summary = "移除船务费结算单")
    @PostMapping("paymentRequest.removeLogisticsSettlement")
    public PaymentRequestDto removeLogisticsSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.removeLogisticsSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "查询可添加的调放样申请")
    @GetMapping("paymentRequest.listAvailableSampleApplications")
    public List<PurchaseSampleApplicationSimpleDto> listAvailableSampleApplications(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableSampleApplications(paymentRequestId);
    }

    @Operation(summary = "添加调放样申请")
    @PostMapping("paymentRequest.addSampleApplication")
    public PaymentRequestDto addSampleApplication(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "调放样申请ID") @RequestParam Long applicationId) {
        return service.addSampleApplication(paymentRequestId, applicationId);
    }

    @Operation(summary = "移除调放样申请")
    @PostMapping("paymentRequest.removeSampleApplication")
    public PaymentRequestDto removeSampleApplication(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "调放样申请ID") @RequestParam Long applicationId) {
        return service.removeSampleApplication(paymentRequestId, applicationId);
    }

    @Operation(summary = "查询可添加的关税结算单")
    @GetMapping("paymentRequest.listAvailableTariffSettlements")
    public List<TariffSettlementDto> listAvailableTariffSettlements(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId) {
        return service.listAvailableTariffSettlements(paymentRequestId);
    }

    @Operation(summary = "添加关税结算单")
    @PostMapping("paymentRequest.addTariffSettlement")
    public PaymentRequestDto addTariffSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "关税结算单ID") @RequestParam Long settlementId) {
        return service.addTariffSettlement(paymentRequestId, settlementId);
    }

    @Operation(summary = "移除关税结算单")
    @PostMapping("paymentRequest.removeTariffSettlement")
    public PaymentRequestDto removeTariffSettlement(
        @Parameter(description = "付款申请ID") @RequestParam Long paymentRequestId,
        @Parameter(description = "关税结算单ID") @RequestParam Long settlementId) {
        return service.removeTariffSettlement(paymentRequestId, settlementId);
    }
}
