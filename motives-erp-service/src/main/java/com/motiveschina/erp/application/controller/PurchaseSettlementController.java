package com.motiveschina.erp.application.controller;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.PurchaseSettlementService;
import com.motiveschina.erp.domain.financial.SettlementBizType;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "采购结算管理", description = "采购结算的管理接口")
@RequiredArgsConstructor
public class PurchaseSettlementController {

    private final PurchaseSettlementService purchaseSettlementService;
    private final PurchaseSettlementConverter purchaseSettlementConverter;


    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseSettlement.getById")
    public Optional<PurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseSettlementConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSettlement.query")
    public PageResult<PurchaseSettlementDto> query(@ParameterObject PurchaseSettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        query.setType(Lists.newArrayList(SettlementBizType.FABRIC_SETTLEMENT,SettlementBizType.ACCESSORY_SETTLEMENT));
        var result = purchaseSettlementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(purchaseSettlementConverter::toDto);
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("purchaseSettlement.items")
    public List<PurchaseSettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                 @Parameter(description = "结算单ID") @RequestParam(required = false) Long settlementOrderId) {
        return purchaseSettlementService.items(settlementId)
            .map(settlement -> purchaseSettlementConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Operation(summary = "创建结算单")
    @PostMapping("purchaseSettlement.createOrder")
    public SettlementOrderDto createOrder(@Valid @RequestBody SettlementOrderCommand command) {
        var order = purchaseSettlementService.createOrder(command);
        return purchaseSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("purchaseSettlement.submitOrder")
    public SettlementOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        var order = purchaseSettlementService.submitOrder(orderId);
        return purchaseSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("purchaseSettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                            @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        purchaseSettlementService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("purchaseSettlement.complete")
    public PurchaseSettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = purchaseSettlementService.complete(settlementId);
        return purchaseSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "回退结算")
    @PostMapping("purchaseSettlement.rollback")
    public PurchaseSettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = purchaseSettlementService.rollback(settlementId);
        return purchaseSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("purchaseSettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementOrderItemsCommand command) {
        purchaseSettlementService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("purchaseSettlement.updateOtherFeeSettled")
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettledCommand command) {
        purchaseSettlementService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询扣补款明细列表")
    @GetMapping("purchaseSettlement.feeDetails")
    public List<SettlementOrderFeeDetailDto> feeDetails(@Parameter(description = "结算单ID") @RequestParam Long settlementOrderId) {
        return purchaseSettlementService.feeDetails(settlementOrderId)
            .stream()
            .map(purchaseSettlementConverter::toFeeDetailDto)
            .toList();
    }

    @Operation(summary = "保存结算单扣补款明细")
    @PostMapping("purchaseSettlement.saveOrderFeeDetails")
    public void saveOrderFeeDetails(@Valid @RequestBody SettlementOrderFeeDetailsCommand command) {
        purchaseSettlementService.saveOrderFeeDetails(command);
    }

    @Operation(summary = "删除结算单扣补款明细")
    @PostMapping("purchaseSettlement.deleteOrderFeeDetails")
    public void deleteOrderFeeDetails(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                      @Parameter(description = "结算单ID") @RequestParam Long settlementOrderId,
                                      @RequestBody List<Long> detailIds) {
        purchaseSettlementService.deleteOrderFeeDetails(settlementId, settlementOrderId, detailIds);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("purchaseSettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var bulkOrderIds = purchaseSettlementService.getSettlementBulkOrderIds(settlementId);
        return purchaseSettlementConverter.toBulkOrderVo(bulkOrderIds);
    }

    @Operation(summary = "查询其他费用明细列表")
    @GetMapping("purchaseSettlement.otherFees")
    public List<PurchaseSettlementOtherFeeDto> otherFees(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var otherFees = purchaseSettlementService.getOtherFees(settlementId);
        return purchaseSettlementConverter.toOtherFeeDtos(otherFees, settlementId);
    }
}

