package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementFeeDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementInvoiceMatchReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseSettlementPickReceiptItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseSettlementPickReceiptItemQuery;
import com.motiveschina.erp.application.model.query.MaterialPurchaseSettlementQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseSettlementService;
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
public class MaterialPurchaseSettlementController {

    private final MaterialPurchaseSettlementService service;

    @Operation(summary = "创建结算单")
    @PostMapping("materialPurchaseSettlement.create")
    public MaterialPurchaseSettlementDto create(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.create(contractId);
    }

    @Operation(summary = "查询可添加的收料单")
    @GetMapping("materialPurchaseSettlement.availableReceipts")
    public List<MaterialPurchaseReceiptDto> availableReceipts(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.availableReceipts(contractId);
    }

    @Operation(summary = "可添加的收料单列表")
    @GetMapping("materialPurchaseSettlement.listAvailableReceipts")
    public List<MaterialPurchaseReceiptDto> listAvailableReceipts(
        @Parameter(description = "合同ID") @RequestParam Long contractId) {
        return service.listAvailableReceipts(contractId);
    }

    @Operation(summary = "已绑定的收料条目列表")
    @GetMapping("materialPurchaseSettlement.listBoundReceiptItems")
    public List<MaterialPurchaseReceiptItemDto> listBoundReceiptItems(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId) {
        return service.listBoundReceiptItems(settlementId);
    }

    @Operation(summary = "添加收料批次")
    @PostMapping("materialPurchaseSettlement.addReceipts")
    public MaterialPurchaseSettlementDto addReceipts(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @RequestBody List<Long> receiptIds) {
        return service.addReceipts(settlementId, receiptIds);
    }

    @Operation(summary = "移除收料批次")
    @PostMapping("materialPurchaseSettlement.removeReceipt")
    public MaterialPurchaseSettlementDto removeReceipt(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        return service.removeReceipt(settlementId, receiptId);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPurchaseSettlement.getById")
    public Optional<MaterialPurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "根据收料单ID获取")
    @GetMapping("materialPurchaseSettlement.getByReceiptId")
    public Optional<MaterialPurchaseSettlementDto> getByReceiptId(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        return service.getByReceiptId(receiptId);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseSettlement.query")
    public PageResult<MaterialPurchaseSettlementDto> query(
        @ParameterObject MaterialPurchaseSettlementQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "发票登记-选择结算单：分页查询结算条目")
    @GetMapping("materialPurchaseSettlement.queryPickReceiptItems")
    public PageResult<MaterialPurchaseSettlementPickReceiptItemDto> queryPickReceiptItems(
        @ParameterObject MaterialPurchaseSettlementPickReceiptItemQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.queryPickReceiptItems(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "更新结算条目")
    @PostMapping("materialPurchaseSettlement.updateItems")
    public MaterialPurchaseSettlementDto updateItems(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody List<MaterialPurchaseReceiptItemDto> itemDtos) {
        return service.updateItems(id, itemDtos);
    }

    @Operation(summary = "采购结算单-读取发票登记匹配条目（字段与选择结算条目一致）")
    @GetMapping("materialPurchaseSettlement.invoiceMatchReceiptItems")
    public List<MaterialPurchaseSettlementInvoiceMatchReceiptItemDto> invoiceMatchReceiptItems(
        @Parameter(description = "结算单ID") @RequestParam Long id) {
        return service.listInvoiceMatchReceiptItems(id);
    }

    @Operation(summary = "选择合同附加费用")
    @PostMapping("materialPurchaseSettlement.selectContractFees")
    public MaterialPurchaseSettlementDto selectContractFees(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @RequestBody List<Long> contractFeeIds) {
        return service.selectContractFees(id, contractFeeIds);
    }

    @Operation(summary = "添加结算附加费用")
    @PostMapping("materialPurchaseSettlement.addFee")
    public MaterialPurchaseSettlementDto addFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody MaterialPurchaseSettlementFeeDto feeDto) {
        return service.addFee(id, feeDto);
    }

    @Operation(summary = "更新结算附加费用")
    @PostMapping("materialPurchaseSettlement.updateFee")
    public MaterialPurchaseSettlementDto updateFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Valid @RequestBody MaterialPurchaseSettlementFeeDto feeDto) {
        return service.updateFee(id, feeDto);
    }

    @Operation(summary = "删除结算附加费用")
    @PostMapping("materialPurchaseSettlement.removeFee")
    public MaterialPurchaseSettlementDto removeFee(
        @Parameter(description = "结算单ID") @RequestParam Long id,
        @Parameter(description = "费用ID") @RequestParam Long feeId) {
        return service.removeFee(id, feeId);
    }

    @Operation(summary = "更新收料批次附加费用")
    @PostMapping("materialPurchaseSettlement.updateItemFees")
    public MaterialPurchaseSettlementDto updateItemFees(
        @Parameter(description = "结算单ID") @RequestParam Long settlementId,
        @Parameter(description = "收料批次ID") @RequestParam Long itemId,
        @Valid @RequestBody List<MaterialPurchaseSettlementFeeDto> fees) {
        return service.updateItemFees(settlementId, itemId, fees);
    }

    @Operation(summary = "保存结算信息")
    @PostMapping("materialPurchaseSettlement.save")
    public MaterialPurchaseSettlementDto save(@Valid @RequestBody MaterialPurchaseSettlementDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPurchaseSettlement.submit")
    public MaterialPurchaseSettlementDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPurchaseSettlement.revoke")
    public MaterialPurchaseSettlementDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPurchaseSettlement.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}
