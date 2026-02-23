package com.motiveschina.erp.application.controller;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.model.command.OtherFeeSettleCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCreateCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderUpdateItemsCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliverySettlementDto;
import com.motiveschina.erp.application.model.dto.DeliverySettlementItemDto;
import com.motiveschina.erp.application.model.dto.SettlementRequestOrderDto;
import com.motiveschina.erp.application.model.query.DeliverySettlementQuery;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.service.DeliverySettlementRequestService;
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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "出运结算管理", description = "出运结算的管理接口")
@RequiredArgsConstructor
public class DeliverySettlementRequestController {

    private final DeliverySettlementRequestService deliverySettlementRequestService;

    @Operation(summary = "根据ID获取")
    @GetMapping("deliverySettlement.getById")
    public Optional<DeliverySettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliverySettlementRequestService.items(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("deliverySettlement.query")
    public PageResult<DeliverySettlementDto> query(@ParameterObject DeliverySettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        query.setType(Lists.newArrayList(SettlementRequestBizType.DELIVERY_SETTLEMENT));
        var result = deliverySettlementRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("deliverySettlement.items")
    public List<DeliverySettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                 @Parameter(description = "结算单ID") @RequestParam(required = false) Long settlementOrderId) {
        return deliverySettlementRequestService.items(settlementId)
            .map(settlement -> deliverySettlementRequestService.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Operation(summary = "查询出运明细列表")
    @GetMapping("deliverySettlement.shipments")
    public List<BulkShipmentDto> shipments(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return deliverySettlementRequestService.shipments(settlementId);
    }

    @Operation(summary = "创建结算单")
    @PostMapping("deliverySettlement.createOrder")
    public SettlementRequestOrderDto createOrder(@Valid @RequestBody SettlementRequestOrderCreateCommand command) {
        return deliverySettlementRequestService.createOrder(command);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("deliverySettlement.submitOrder")
    public SettlementRequestOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        return deliverySettlementRequestService.submitOrder(orderId);
    }

    @Operation(summary = "删除结算单")
    @PostMapping("deliverySettlement.deleteOrder")
    public void deleteOrder(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                            @Parameter(description = "结算单ID") @RequestParam Long orderId) {
        deliverySettlementRequestService.deleteOrder(settlementId, orderId);
    }

    @Operation(summary = "完结结算")
    @PostMapping("deliverySettlement.complete")
    public DeliverySettlementDto complete(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return deliverySettlementRequestService.complete(settlementId);
    }

    @Operation(summary = "回退结算")
    @PostMapping("deliverySettlement.rollback")
    public DeliverySettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        return deliverySettlementRequestService.rollback(settlementId);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("deliverySettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementRequestOrderUpdateItemsCommand command) {
        deliverySettlementRequestService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("deliverySettlement.updateOtherFeeSettled")
    @Deprecated
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettleCommand command) {
        deliverySettlementRequestService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("deliverySettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var bulkOrderIds = deliverySettlementRequestService.getSettlementBulkOrderIds(settlementId);
        return deliverySettlementRequestService.toBulkOrderVo(bulkOrderIds);
    }

}
