package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ShippingSettlementConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderFeeDetailsCommand;
import com.motiveschina.erp.application.model.command.SettlementOrderItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.query.ShippingSettlementQuery;
import com.motiveschina.erp.application.service.ShippingSettlementService;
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
@Tag(name = "出运结算管理", description = "出运结算的管理接口")
@RequiredArgsConstructor
public class ShippingSettlementController {

    private final ShippingSettlementService shippingSettlementService;
    private final ShippingSettlementConverter shippingSettlementConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("shippingSettlement.getById")
    public Optional<ShippingSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return shippingSettlementConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("shippingSettlement.query")
    public PageResult<ShippingSettlementDto> query(@ParameterObject ShippingSettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = shippingSettlementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(shippingSettlementConverter::toDto);
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("shippingSettlement.items")
    public List<ShippingSettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                 @Parameter(description = "结算单ID") @RequestParam(required = false) Long settlementOrderId) {
        return shippingSettlementService.items(settlementId)
            .map(settlement -> shippingSettlementConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Operation(summary = "创建结算单")
    @PostMapping("shippingSettlement.createOrder")
    public SettlementOrderDto createOrder(@Valid @RequestBody SettlementOrderCommand command) {
        var order = shippingSettlementService.createOrder(command);
        return shippingSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("shippingSettlement.submitOrder")
    public SettlementOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        var order = shippingSettlementService.submitOrder(orderId);
        return shippingSettlementConverter.toOrderDto(order);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("shippingSettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                            @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        shippingSettlementService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("shippingSettlement.complete")
    public ShippingSettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = shippingSettlementService.complete(settlementId);
        return shippingSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "回退结算")
    @PostMapping("shippingSettlement.rollback")
    public ShippingSettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = shippingSettlementService.rollback(settlementId);
        return shippingSettlementConverter.toDto(settlement);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("shippingSettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementOrderItemsCommand command) {
        shippingSettlementService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("shippingSettlement.updateOtherFeeSettled")
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettledCommand command) {
        shippingSettlementService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询扣补款明细列表")
    @GetMapping("shippingSettlement.feeDetails")
    public List<SettlementOrderFeeDetailDto> feeDetails(@Parameter(description = "结算单ID") @RequestParam Long settlementOrderId) {
        return shippingSettlementService.feeDetails(settlementOrderId)
            .stream()
            .map(shippingSettlementConverter::toFeeDetailDto)
            .toList();
    }

    @Operation(summary = "保存结算单扣补款明细")
    @PostMapping("shippingSettlement.saveOrderFeeDetails")
    public void saveOrderFeeDetails(@Valid @RequestBody SettlementOrderFeeDetailsCommand command) {
        shippingSettlementService.saveOrderFeeDetails(command);
    }

    @Operation(summary = "删除结算单扣补款明细")
    @PostMapping("shippingSettlement.deleteOrderFeeDetails")
    public void deleteOrderFeeDetails(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                      @Parameter(description = "结算单ID") @RequestParam Long settlementOrderId,
                                      @RequestBody List<Long> detailIds) {
        shippingSettlementService.deleteOrderFeeDetails(settlementId, settlementOrderId, detailIds);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("shippingSettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var bulkOrderIds = shippingSettlementService.getSettlementBulkOrderIds(settlementId);
        return shippingSettlementConverter.toBulkOrderVo(bulkOrderIds);
    }

    @Operation(summary = "查询其他费用明细列表")
    @GetMapping("shippingSettlement.otherFees")
    public List<ProductionSettlementOtherFeeDto> otherFees(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var otherFees = shippingSettlementService.getOtherFees(settlementId);
        return shippingSettlementConverter.toOtherFeeDtos(otherFees, settlementId);
    }
}
