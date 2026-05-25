package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.OtherFeeDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.command.PurchaseSettlementAllocateOtherFeeCommand;
import com.motiveschina.erp.application.model.command.PurchaseSettlementItemSettleCommand;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementInvoiceMatchReceiptItemDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.query.PurchaseSettlementPickReceiptItemQuery;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.PurchaseSettlementService;
import com.motiveschina.erp.framework.utils.AssertionUtils;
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
@Tag(name = "采购结算单管理")
@RequiredArgsConstructor
public class PurchaseSettlementController {

    private final PurchaseSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("purchaseSettlement.create")
    public PurchaseSettlementDto create(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.create(contractId);
    }

    @Operation(summary = "查询可添加的收料单")
    @GetMapping("purchaseSettlement.availableReceipts")
    public List<MaterialReceiptDto> availableReceipts(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.availableReceipts(contractId);
    }

    @Operation(summary = "可添加的收料单列表")
    @GetMapping("purchaseSettlement.listAvailableReceipts")
    public List<MaterialReceiptDto> listAvailableReceipts(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.listAvailableReceipts(contractId);
    }

    @Operation(summary = "查询结算单关联的收料单")
    @GetMapping("purchaseSettlement.getReceipts")
    public List<MaterialReceiptDto> getReceipts(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.getReceipts(settlementId);
    }

    @Operation(summary = "已绑定的收料条目列表")
    @GetMapping("purchaseSettlement.listBoundBatches")
    public List<MaterialBatchDto> listBoundBatches(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listBoundBatches(settlementId);
    }

    @Operation(summary = "添加收料批次")
    @PostMapping("purchaseSettlement.addReceipts")
    public PurchaseSettlementDto addReceipts(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @RequestBody List<Long> receiptIds) {
        return service.addReceipts(settlementId, receiptIds);
    }

    @Operation(summary = "移除收料批次")
    @PostMapping("purchaseSettlement.removeReceipt")
    public PurchaseSettlementDto removeReceipt(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        return service.removeReceipt(settlementId, receiptId);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseSettlement.getById")
    public Optional<PurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "根据收料单ID获取")
    @GetMapping("purchaseSettlement.getByReceiptId")
    public Optional<PurchaseSettlementDto> getByReceiptId(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        return service.getByReceiptId(receiptId);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSettlement.query")
    public PageResult<PurchaseSettlementDto> query(
        @ParameterObject PurchaseSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "发票登记-选择结算单：分页查询结算条目")
    @GetMapping("purchaseSettlement.queryPickBatches")
    public PageResult<PurchaseSettlementPickReceiptItemDto> queryPickBatches(
        @ParameterObject PurchaseSettlementPickReceiptItemQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.queryPickBatches(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "结算条目结算")
    @PostMapping("purchaseSettlement.settleItems")
    public PurchaseSettlementDto settleItems(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody PurchaseSettlementItemSettleCommand command) {
        AssertionUtils.must(id.equals(command.getSettlementId()), "结算单ID不一致");
        return service.settleItems(command);
    }

    @Operation(summary = "采购结算单-读取发票登记匹配条目（字段与选择结算条目一致）")
    @GetMapping("purchaseSettlement.invoiceMatchBatches")
    public List<PurchaseSettlementInvoiceMatchReceiptItemDto> invoiceMatchReceiptItems(
        @Parameter(description = "结算单ID") @RequestParam Long id) {
        return service.listInvoiceMatchBatches(id);
    }

    @Operation(summary = "选择合同附加费用")
    @PostMapping("purchaseSettlement.selectContractFees")
    public PurchaseSettlementDto selectContractFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<Long> contractFeeIds) {
        return service.selectContractFees(id, contractFeeIds);
    }

    @Operation(summary = "添加结算附加费用")
    @PostMapping("purchaseSettlement.addFee")
    public PurchaseSettlementDto addFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody PurchaseSettlementFeeDto feeDto) {
        return service.addFee(id, feeDto);
    }

    @Operation(summary = "更新结算附加费用")
    @PostMapping("purchaseSettlement.updateFee")
    public PurchaseSettlementDto updateFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody PurchaseSettlementFeeDto feeDto) {
        return service.updateFee(id, feeDto);
    }

    @Operation(summary = "删除结算附加费用")
    @PostMapping("purchaseSettlement.removeFee")
    public PurchaseSettlementDto removeFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "费用ID") @RequestParam Long feeId) {
        return service.removeFee(id, feeId);
    }

    @Operation(summary = "更新收料批次附加费用")
    @PostMapping("purchaseSettlement.updateItemFees")
    public PurchaseSettlementDto updateItemFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "收料批次ID") @RequestParam Long itemId,
        @Valid @RequestBody List<PurchaseSettlementFeeDto> fees) {
        return service.updateItemFees(settlementId, itemId, fees);
    }

    @Operation(summary = "保存结算信息")
    @PostMapping("purchaseSettlement.save")
    public PurchaseSettlementDto save(@Valid @RequestBody PurchaseSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("purchaseSettlement.submit")
    public PurchaseSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("purchaseSettlement.revoke")
    public PurchaseSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "查询可关联费用列表")
    @GetMapping("purchaseSettlement.listAvailableOtherFees")
    public List<OtherFeeDto> listAvailableOtherFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listAvailableOtherFees(settlementId);
    }

    @Operation(summary = "费用关联采购结算")
    @PostMapping("purchaseSettlement.includeOtherFee")
    public PurchaseSettlementDto includeOtherFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.includeOtherFee(settlementId, otherFeeId);
    }

    @Operation(summary = "移除费用关联")
    @PostMapping("purchaseSettlement.removeOtherFee")
    public PurchaseSettlementDto removeOtherFee(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "费用登记ID") @RequestParam Long otherFeeId) {
        return service.removeOtherFee(settlementId, otherFeeId);
    }

    @Operation(summary = "分摊费用到批次")
    @PostMapping("purchaseSettlement.allocateOtherFee")
    public PurchaseSettlementDto allocateOtherFee(
        @Valid @RequestBody PurchaseSettlementAllocateOtherFeeCommand command) {
        return service.allocateOtherFee(command);
    }
}
