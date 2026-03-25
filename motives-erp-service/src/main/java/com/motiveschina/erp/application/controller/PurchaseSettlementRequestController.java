package com.motiveschina.erp.application.controller;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.service.PurchaseSettlementRequestService;
import com.motiveschina.erp.domain.financial.SettlementRequestBizType;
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
@Tag(name = "采购结算管理", description = "采购结算的管理接口")
@RequiredArgsConstructor
public class PurchaseSettlementRequestController {

    private final PurchaseSettlementRequestService purchaseSettlementRequestService;

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseSettlement.getById")
    public Optional<PurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseSettlementRequestService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSettlement.query")
    public PageResult<PurchaseSettlementDto> query(@ParameterObject PurchaseSettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        query.setType(Lists.newArrayList(SettlementRequestBizType.FABRIC_SETTLEMENT, SettlementRequestBizType.ACCESSORY_SETTLEMENT));
        var result = purchaseSettlementRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("purchaseSettlement.items")
    public List<PurchaseSettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                 @Parameter(description = "结算单ID") @RequestParam(required = false) Long settlementOrderId) {
        return purchaseSettlementRequestService.items(settlementId, settlementOrderId);
    }

    @Operation(summary = "按结算项 ID 批量查询明细")
    @PostMapping("purchaseSettlement.itemsByIds")
    public List<PurchaseSettlementItemDto> itemsByIds(@RequestBody List<Long> settlementItemIds) {
        return purchaseSettlementRequestService.itemsBySettlementItemIds(settlementItemIds);
    }

    @Operation(summary = "创建结算单")
    @PostMapping("purchaseSettlement.createOrder")
    public SettlementRequestOrderDto createOrder(@Valid @RequestBody SettlementRequestOrderCreateCommand command) {
        return purchaseSettlementRequestService.createOrder(command);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("purchaseSettlement.submitOrder")
    public SettlementRequestOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        return purchaseSettlementRequestService.submitOrder(orderId);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("purchaseSettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                            @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        purchaseSettlementRequestService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("purchaseSettlement.complete")
    public PurchaseSettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return purchaseSettlementRequestService.complete(settlementId);
    }

    @Operation(summary = "回退结算")
    @PostMapping("purchaseSettlement.rollback")
    public PurchaseSettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return purchaseSettlementRequestService.rollback(settlementId);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("purchaseSettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementRequestOrderUpdateItemsCommand command) {
        purchaseSettlementRequestService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("purchaseSettlement.updateOtherFeeSettled")
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettleCommand command) {
        purchaseSettlementRequestService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询扣补款明细列表")
    @GetMapping("purchaseSettlement.feeDetails")
    public List<SettlementRequestOrderFeeDetailDto> feeDetails(@Parameter(description = "结算单ID") @RequestParam Long settlementOrderId) {
        return purchaseSettlementRequestService.feeDetails(settlementOrderId);
    }

    @Operation(summary = "保存结算单扣补款明细")
    @PostMapping("purchaseSettlement.saveOrderFeeDetails")
    public void saveOrderFeeDetails(@Valid @RequestBody SettlementRequestOrderUpdateFeeDetailsCommand command) {
        purchaseSettlementRequestService.saveOrderFeeDetails(command);
    }

    @Operation(summary = "删除结算单扣补款明细")
    @PostMapping("purchaseSettlement.deleteOrderFeeDetails")
    public void deleteOrderFeeDetails(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                      @Parameter(description = "结算单ID") @RequestParam Long settlementOrderId,
                                      @RequestBody List<Long> detailIds) {
        purchaseSettlementRequestService.deleteOrderFeeDetails(settlementId, settlementOrderId, detailIds);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("purchaseSettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return purchaseSettlementRequestService.getSettlementBulkOrderIds(settlementId);
    }

    @Operation(summary = "查询其他费用明细列表")
    @GetMapping("purchaseSettlement.otherFees")
    public List<PurchaseSettlementOtherFeeDto> otherFees(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return purchaseSettlementRequestService.getOtherFees(settlementId);
    }
}

