package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.*;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.MaterialPurchaseOrderQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseOrderService;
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
@Tag(name = "物料采购订单管理", description = "物料采购订单的管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseOrderController {

    private final MaterialPurchaseOrderService materialPurchaseOrderService;
    private final MaterialPurchaseOrderConverter materialPurchaseOrderConverter;
    private final MaterialPurchaseItemConverter materialPurchaseItemConverter;
    private final MaterialPurchaseDetailConverter materialPurchaseDetailConverter;
    private final MaterialPlanConverter materialPlanConverter;
    private final MaterialPurchaseContractConverter materialPurchaseContractConverter;
    private final MaterialPurchaseOtherFeeConverter materialPurchaseOtherFeeConverter;

    @Operation(summary = "保存")
    @PostMapping("materialPurchaseOrder.save")
    public MaterialPurchaseOrderDto save(@Valid @RequestBody MaterialPurchaseOrderDto dto) {
        var order = materialPurchaseOrderService.save(dto);
        return materialPurchaseOrderConverter.toDto(order);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPurchaseOrder.getById")
    public Optional<MaterialPurchaseOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseOrderConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPurchaseOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseOrderService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseOrder.query")
    public PageResult<MaterialPurchaseOrderDto> query(@ParameterObject MaterialPurchaseOrderQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPurchaseOrderConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPurchaseOrder.submit")
    public MaterialPurchaseOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var order = materialPurchaseOrderService.submit(id);
        return materialPurchaseOrderConverter.toDto(order);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPurchaseOrder.revoke")
    public MaterialPurchaseOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var order = materialPurchaseOrderService.revoke(id);
        return materialPurchaseOrderConverter.toDto(order);
    }

    @Operation(summary = "保存采购项")
    @PostMapping("materialPurchaseOrder.saveItems")
    public List<MaterialPurchaseItemDto> saveItems(@Parameter(description = "采购订单ID") @RequestParam Long orderId,
                                                    @Valid @RequestBody List<MaterialPurchaseItemDto> itemDtos) {
        var items = materialPurchaseOrderService.saveItems(orderId, itemDtos);
        return items.stream().map(materialPurchaseItemConverter::toDto).toList();
    }

    @Operation(summary = "删除采购项")
    @PostMapping("materialPurchaseOrder.deleteItems")
    public void deleteItems(@RequestBody List<Long> itemIds) {
        materialPurchaseOrderService.deleteItems(itemIds);
    }

    @Operation(summary = "查询采购项列表")
    @GetMapping("materialPurchaseOrder.listItems")
    public List<MaterialPurchaseItemDto> listItems(@Parameter(description = "采购订单ID") @RequestParam Long orderId) {
        var items = materialPurchaseOrderService.listItems(orderId);
        return items.stream().map(materialPurchaseItemConverter::toDto).toList();
    }

    @Operation(summary = "查询采购明细列表")
    @GetMapping("materialPurchaseOrder.listDetails")
    public List<MaterialPurchaseDetailDto> listDetails(@Parameter(description = "采购项ID") @RequestParam Long itemId) {
        var details = materialPurchaseOrderService.listDetails(itemId);
        return details.stream().map(materialPurchaseDetailConverter::toDto).toList();
    }

    @Operation(summary = "列出可用物料计划")
    @GetMapping("materialPurchaseOrder.listAvailableMaterialPlans")
    public List<MaterialPlanDto> listAvailableMaterialPlans(@Parameter(description = "采购订单ID") @RequestParam Long orderId) {
        return materialPurchaseOrderService.listAvailableMaterialPlans(orderId)
            .stream()
            .map(materialPlanConverter::toPlanDto)
            .toList();
    }

    @Operation(summary = "保存采购合同")
    @PostMapping("materialPurchaseOrder.saveContract")
    public MaterialPurchaseContractDto saveContract(@Parameter(description = "采购单ID") @RequestParam Long orderId,
                                                    @Valid @RequestBody MaterialPurchaseContractDto contractDto) {
        var contract = materialPurchaseOrderService.saveContract(orderId, contractDto);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "提交采购合同")
    @PostMapping("materialPurchaseOrder.submitContract")
    public MaterialPurchaseContractDto submitContract(@Parameter(description = "采购单ID") @RequestParam Long orderId) {
        var contract = materialPurchaseOrderService.submitContract(orderId);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "撤销采购合同")
    @PostMapping("materialPurchaseOrder.revokeContract")
    public MaterialPurchaseContractDto revokeContract(@Parameter(description = "采购单ID") @RequestParam Long orderId) {
        var contract = materialPurchaseOrderService.revokeContract(orderId);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "重新生成采购合同文件")
    @PostMapping("materialPurchaseOrder.regenerateContract")
    public MaterialPurchaseContractDto regenerateContract(@Parameter(description = "采购单ID") @RequestParam Long orderId) {
        var contract = materialPurchaseOrderService.regenerateContract(orderId);
        return materialPurchaseContractConverter.toDto(contract);
    }

    @Operation(summary = "保存其他费用")
    @PostMapping("materialPurchaseOrder.saveOtherFee")
    public MaterialPurchaseOtherFeeDto saveOtherFee(@Parameter(description = "采购订单ID") @RequestParam Long orderId,
                                                    @Valid @RequestBody MaterialPurchaseOtherFeeDto dto) {
        var fee = materialPurchaseOrderService.saveOtherFee(orderId, dto);
        return materialPurchaseOtherFeeConverter.toDto(fee);
    }

    @Operation(summary = "删除其他费用")
    @PostMapping("materialPurchaseOrder.deleteOtherFee")
    public void deleteOtherFee(@Parameter(description = "其他费用ID") @RequestParam Long feeId) {
        materialPurchaseOrderService.deleteOtherFee(feeId);
    }

    @Operation(summary = "查询其他费用列表")
    @GetMapping("materialPurchaseOrder.listOtherFees")
    public List<MaterialPurchaseOtherFeeDto> listOtherFees(@Parameter(description = "采购订单ID") @RequestParam Long orderId) {
        var fees = materialPurchaseOrderService.listOtherFees(orderId);
        return fees.stream()
            .map(materialPurchaseOtherFeeConverter::toDto)
            .filter(f -> f != null)
            .toList();
    }

    @Operation(summary = "提交其他费用")
    @PostMapping("materialPurchaseOrder.submitOtherFee")
    public MaterialPurchaseOtherFeeDto submitOtherFee(@Parameter(description = "其他费用ID") @RequestParam Long feeId) {
        var fee = materialPurchaseOrderService.submitOtherFee(feeId);
        return materialPurchaseOtherFeeConverter.toDto(fee);
    }

    @Operation(summary = "撤销其他费用")
    @PostMapping("materialPurchaseOrder.revokeOtherFee")
    public MaterialPurchaseOtherFeeDto revokeOtherFee(@Parameter(description = "其他费用ID") @RequestParam Long feeId) {
        var fee = materialPurchaseOrderService.revokeOtherFee(feeId);
        return materialPurchaseOtherFeeConverter.toDto(fee);
    }

    @Operation(summary = "查询可用销售订单ID列表")
    @GetMapping("materialPurchaseOrder.listAvailableSalesOrderIds")
    public List<Long> listAvailableSalesOrderIds(@Parameter(description = "采购订单ID") @RequestParam Long orderId) {
        return materialPurchaseOrderService.listAvailableSalesOrderIds(orderId);
    }
}

