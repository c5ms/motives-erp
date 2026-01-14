package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionSettlementConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.query.ProductionSettlementQuery;
import com.motiveschina.erp.application.service.ProductionSettlementService;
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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "加工结算管理", description = "加工结算的管理接口")
@RequiredArgsConstructor
public class ProductionSettlementController {

    private final ProductionSettlementService productionSettlementService;
    private final ProductionSettlementConverter productionSettlementConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionSettlement.getById")
    public Optional<ProductionSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionSettlementConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionSettlement.query")
    public PageResult<ProductionSettlementDto> query(@ParameterObject ProductionSettlementQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionSettlementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionSettlementConverter::toDto);
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("productionSettlement.items")
    public List<ProductionSettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                   @Parameter(description = "结算需求ID") @RequestParam(required = false) Long settlementOrderId) {
        return productionSettlementService.items(settlementId)
            .map(settlement -> productionSettlementConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Operation(summary = "创建结算单")
    @PostMapping("productionSettlement.createOrder")
    public SettlementOrderDto createOrder(@Valid @RequestBody SettlementOrderCommand command) {
        var order = productionSettlementService.createOrder(command);
        return productionSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("productionSettlement.submitOrder")
    public SettlementOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        var order = productionSettlementService.submitOrder(orderId);
        return productionSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("productionSettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                           @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        productionSettlementService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("productionSettlement.complete")
    public ProductionSettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = productionSettlementService.complete(settlementId);
        return productionSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "回退结算")
    @PostMapping("productionSettlement.rollback")
    public ProductionSettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = productionSettlementService.rollback(settlementId);
        return productionSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("productionSettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementOrderItemsCommand command) {
        productionSettlementService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("productionSettlement.updateOtherFeeSettled")
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettledCommand command) {
        productionSettlementService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询扣补款明细列表")
    @GetMapping("productionSettlement.feeDetails")
    public List<SettlementOrderFeeDetailDto> feeDetails(@Parameter(description = "结算单ID") @RequestParam Long settlementOrderId) {
        return productionSettlementService.feeDetails(settlementOrderId)
            .stream()
            .map(productionSettlementConverter::toFeeDetailDto)
            .toList();
    }

    @Operation(summary = "保存结算单扣补款明细")
    @PostMapping("productionSettlement.saveOrderFeeDetails")
    public void saveOrderFeeDetails(@Valid @RequestBody SettlementOrderFeeDetailsCommand command) {
        productionSettlementService.saveOrderFeeDetails(command);
    }

    @Operation(summary = "删除结算单扣补款明细")
    @PostMapping("productionSettlement.deleteOrderFeeDetails")
    public void deleteOrderFeeDetails(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                     @Parameter(description = "结算单ID") @RequestParam Long settlementOrderId,
                                     @RequestBody List<Long> detailIds) {
        productionSettlementService.deleteOrderFeeDetails(settlementId, settlementOrderId, detailIds);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("productionSettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var bulkOrderIds = productionSettlementService.getSettlementBulkOrderIds(settlementId);
        return productionSettlementConverter.toBulkOrderVo(bulkOrderIds);
    }

    @Operation(summary = "查询其他费用明细列表")
    @GetMapping("productionSettlement.otherFees")
    public List<ProductionSettlementOtherFeeDto> otherFees(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var otherFees = productionSettlementService.getOtherFees(settlementId);
        return productionSettlementConverter.toOtherFeeDtos(otherFees, settlementId);
    }
}

