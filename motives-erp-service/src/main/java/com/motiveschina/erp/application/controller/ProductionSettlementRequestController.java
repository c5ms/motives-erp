package com.motiveschina.erp.application.controller;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.service.ProductionSettlementRequestService;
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
@Tag(name = "加工结算管理", description = "加工结算的管理接口")
@RequiredArgsConstructor
public class ProductionSettlementRequestController {

    private final ProductionSettlementRequestService productionSettlementRequestService;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionSettlement.getById")
    public Optional<ProductionSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionSettlementRequestService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionSettlement.query")
    public PageResult<ProductionSettlementDto> query(@ParameterObject ProductionSettlementQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        query.setType(Lists.newArrayList(SettlementRequestBizType.PRODUCTION_SETTLEMENT));
        var result = productionSettlementRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("productionSettlement.items")
    public List<ProductionSettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                   @Parameter(description = "结算需求ID") @RequestParam(required = false) Long settlementOrderId) {
        return productionSettlementRequestService.items(settlementId, settlementOrderId);
    }

    @Operation(summary = "创建结算单")
    @PostMapping("productionSettlement.createOrder")
    public SettlementRequestOrderDto createOrder(@Valid @RequestBody SettlementRequestOrderCreateCommand command) {
        return productionSettlementRequestService.createOrder(command);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("productionSettlement.submitOrder")
    public SettlementRequestOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        return productionSettlementRequestService.submitOrder(orderId);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("productionSettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                            @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        productionSettlementRequestService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("productionSettlement.complete")
    public ProductionSettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return productionSettlementRequestService.complete(settlementId);
    }

    @Operation(summary = "回退结算")
    @PostMapping("productionSettlement.rollback")
    public ProductionSettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return productionSettlementRequestService.rollback(settlementId);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("productionSettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementRequestOrderUpdateItemsCommand command) {
        productionSettlementRequestService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("productionSettlement.updateOtherFeeSettled")
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettleCommand command) {
        productionSettlementRequestService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询扣补款明细列表")
    @GetMapping("productionSettlement.feeDetails")
    public List<SettlementRequestOrderFeeDetailDto> feeDetails(@Parameter(description = "结算单ID") @RequestParam Long settlementOrderId) {
        return productionSettlementRequestService.feeDetails(settlementOrderId);
    }

    @Operation(summary = "保存结算单扣补款明细")
    @PostMapping("productionSettlement.saveOrderFeeDetails")
    public void saveOrderFeeDetails(@Valid @RequestBody SettlementRequestOrderUpdateFeeDetailsCommand command) {
        productionSettlementRequestService.saveOrderFeeDetails(command);
    }

    @Operation(summary = "删除结算单扣补款明细")
    @PostMapping("productionSettlement.deleteOrderFeeDetails")
    public void deleteOrderFeeDetails(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                      @Parameter(description = "结算单ID") @RequestParam Long settlementOrderId,
                                      @RequestBody List<Long> detailIds) {
        productionSettlementRequestService.deleteOrderFeeDetails(settlementId, settlementOrderId, detailIds);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("productionSettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return productionSettlementRequestService.getSettlementBulkOrderIds(settlementId);
    }

    @Operation(summary = "查询其他费用明细列表")
    @GetMapping("productionSettlement.otherFees")
    public List<ProductionSettlementOtherFeeDto> otherFees(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return productionSettlementRequestService.getOtherFees(settlementId);
    }
}

