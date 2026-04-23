package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.GarmentInvoiceCounterpartItemSaveCommand;
import com.motiveschina.erp.application.model.dto.GarmentInvoiceCounterpartDto;
import com.motiveschina.erp.application.service.GarmentInvoiceCounterpartService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "成衣发票对开管理")
@RequiredArgsConstructor
public class GarmentInvoiceCounterpartController {

    private final GarmentInvoiceCounterpartService service;

    @Operation(summary = "分页查询")
    @GetMapping("garmentInvoiceCounterpart.query")
    public PageResult<GarmentInvoiceCounterpartDto> query(
        @Parameter(description = "单号") @RequestParam(required = false) String no,
        @Parameter(description = "状态") @RequestParam(required = false) String status,
        @Parameter(description = "往来账户ID") @RequestParam(required = false) Long companyId,
        @Parameter(description = "出货工厂ID") @RequestParam(required = false) Long outboundFactoryId,
        @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
        @Parameter(description = "款式ID") @RequestParam(required = false) Long styleId,
        @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(no, status, companyId, outboundFactoryId, customerId, styleId, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("garmentInvoiceCounterpart.getById")
    public Optional<GarmentInvoiceCounterpartDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "创建")
    @PostMapping("garmentInvoiceCounterpart.create")
    public GarmentInvoiceCounterpartDto create(@Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return service.create(shipmentId);
    }

    @Operation(summary = "保存")
    @PostMapping("garmentInvoiceCounterpart.save")
    public GarmentInvoiceCounterpartDto save(
        @Parameter(description = "ID") @RequestParam Long id,
        @RequestBody List<GarmentInvoiceCounterpartItemSaveCommand> items) {
        return service.save(id, items);
    }

    @Operation(summary = "一键全部对开")
    @PostMapping("garmentInvoiceCounterpart.markAllCounterparted")
    public GarmentInvoiceCounterpartDto markAllCounterparted(@Parameter(description = "ID") @RequestParam Long id) {
        return service.markAllCounterparted(id);
    }

    @Operation(summary = "一键全部不对开")
    @PostMapping("garmentInvoiceCounterpart.markAllExcluded")
    public GarmentInvoiceCounterpartDto markAllExcluded(@Parameter(description = "ID") @RequestParam Long id) {
        return service.markAllExcluded(id);
    }

    @Operation(summary = "提交")
    @PostMapping("garmentInvoiceCounterpart.submit")
    public GarmentInvoiceCounterpartDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("garmentInvoiceCounterpart.revoke")
    public GarmentInvoiceCounterpartDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("garmentInvoiceCounterpart.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }
}