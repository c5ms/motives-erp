package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.InvoiceMatchRequestBatchAllocateCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestInvoiceIdsCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestInvoiceReceiptAllocationCommand;
import com.motiveschina.erp.application.model.command.InvoiceMatchRequestItemsCommand;
import com.motiveschina.erp.application.model.dto.InvoiceMatchProgressDto;
import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.query.InvoiceMatchRequestQuery;
import com.motiveschina.erp.application.service.InvoiceMatchRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "发票登记", description = "发票与收料匹配登记")
@RequiredArgsConstructor
public class InvoiceMatchRequestController {

    private final InvoiceMatchRequestService invoiceMatchRequestService;

    @Operation(summary = "保存")
    @PostMapping("invoiceMatchRequest.save")
    public InvoiceMatchRequestDto save(@Validated @RequestBody InvoiceMatchRequestDto dto) {
        return invoiceMatchRequestService.save(dto);
    }

    @Operation(summary = "保存发票")
    @PostMapping("invoiceMatchRequest.saveInvoices")
    public InvoiceMatchRequestDto saveInvoices(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @RequestBody(required = false) InvoiceMatchRequestInvoiceIdsCommand cmd) {
        return invoiceMatchRequestService.saveInvoices(id, cmd);
    }

    @Operation(summary = "移除发票")
    @PostMapping("invoiceMatchRequest.removeInvoice")
    public InvoiceMatchRequestDto removeInvoice(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @Parameter(description = "发票ID") @RequestParam("invoiceId") Long invoiceId) {
        return invoiceMatchRequestService.removeInvoice(id, invoiceId);
    }

    @Operation(summary = "保存采购结算收料单明细")
    @PostMapping("invoiceMatchRequest.saveReceiptItems")
    public InvoiceMatchRequestDto saveReceiptItems(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @RequestBody(required = false) InvoiceMatchRequestItemsCommand cmd) {
        return invoiceMatchRequestService.saveReceiptItems(id, cmd);
    }

    @Operation(summary = "移除采购结算收料单明细")
    @PostMapping("invoiceMatchRequest.removeReceiptItem")
    public InvoiceMatchRequestDto removeReceiptItem(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @Parameter(description = "收料条目ID") @RequestParam("materialPurchaseReceiptItemId") Long materialPurchaseReceiptItemId) {
        return invoiceMatchRequestService.removeReceiptItem(id, materialPurchaseReceiptItemId);
    }

    @Operation(summary = "保存发票分配收料明细")
    @PostMapping("invoiceMatchRequest.saveInvoiceReceiptAllocation")
    public InvoiceMatchRequestDto saveInvoiceReceiptAllocation(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @Validated @RequestBody InvoiceMatchRequestInvoiceReceiptAllocationCommand cmd) {
        return invoiceMatchRequestService.saveInvoiceReceiptAllocation(id, cmd);
    }

    @Operation(summary = "清空收料明细的开票分配")
    @PostMapping("invoiceMatchRequest.clearInvoiceReceiptAllocation")
    public InvoiceMatchRequestDto clearInvoiceReceiptAllocation(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @Parameter(description = "收料条目ID") @RequestParam("materialPurchaseReceiptItemId") Long materialPurchaseReceiptItemId) {
        return invoiceMatchRequestService.clearInvoiceReceiptAllocation(id, materialPurchaseReceiptItemId);
    }

    @Operation(summary = "批量分配发票金额")
    @PostMapping("invoiceMatchRequest.batchAllocate")
    public InvoiceMatchRequestDto batchAllocate(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id,
        @Validated @RequestBody InvoiceMatchRequestBatchAllocateCommand cmd) {
        return invoiceMatchRequestService.batchAllocate(id, cmd);
    }

    @Operation(summary = "获取匹配进度")
    @GetMapping("invoiceMatchRequest.getMatchProgress")
    public InvoiceMatchProgressDto getMatchProgress(
        @Parameter(description = "登记单ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.getMatchProgress(id);
    }

    @Operation(summary = "提交")
    @PostMapping("invoiceMatchRequest.submit")
    public InvoiceMatchRequestDto submit(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("invoiceMatchRequest.revoke")
    public InvoiceMatchRequestDto revoke(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("invoiceMatchRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam("id") Long id) {
        invoiceMatchRequestService.delete(id);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("invoiceMatchRequest.getById")
    public Optional<InvoiceMatchRequestDto> getById(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("invoiceMatchRequest.query")
    public PageResult<InvoiceMatchRequestDto> query(@ParameterObject InvoiceMatchRequestQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invoiceMatchRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }
}
