package com.motiveschina.erp.application.controller;

import com.google.common.collect.Lists;
import com.motiveschina.erp.application.converter.DeliverySettlementRequestConverter;
import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.model.command.OtherFeeSettledCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderCommand;
import com.motiveschina.erp.application.model.command.SettlementRequestOrderItemsCommand;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.query.DeliverySettlementQuery;
import com.motiveschina.erp.application.service.DeliverySettlementRequestService;
import com.motiveschina.erp.domain.financial.SettlementRequestRepository;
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
public class DeliverySettlementRequestController {

    private final DeliverySettlementRequestService deliverySettlementRequestService;
    private final DeliverySettlementRequestConverter deliverySettlementRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final SettlementRequestRepository settlementRequestRepository;

    @Operation(summary = "根据ID获取")
    @GetMapping("deliverySettlement.getById")
    public Optional<DeliverySettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return settlementRequestRepository.findById(id).map(deliverySettlementRequestConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("deliverySettlement.query")
    public PageResult<DeliverySettlementDto> query(@ParameterObject DeliverySettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        query.setType(Lists.newArrayList(SettlementRequestBizType.DELIVERY_SETTLEMENT));
        var result = deliverySettlementRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(deliverySettlementRequestConverter::toDto);
    }

    @Operation(summary = "查询结算需求明细列表")
    @GetMapping("deliverySettlement.items")
    public List<DeliverySettlementItemDto> items(@Parameter(description = "结算需求ID") @RequestParam Long settlementId,
                                                 @Parameter(description = "结算单ID") @RequestParam(required = false) Long settlementOrderId) {
        return deliverySettlementRequestService.items(settlementId)
            .map(settlement -> deliverySettlementRequestConverter.toItemDtos(settlement, settlementOrderId))
            .orElse(Collections.emptyList());
    }

    @Operation(summary = "查询出运明细列表")
    @GetMapping("deliverySettlement.shipments")
    public List<BulkShipmentDto> shipments(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var shipments = deliverySettlementRequestService.shipments(settlementId);
        return shipments.stream()
            .map(bulkShipmentConverter::toDto)
            .toList();
    }

    @Operation(summary = "创建结算单")
    @PostMapping("deliverySettlement.createOrder")
    public SettlementRequestOrderDto createOrder(@Valid @RequestBody SettlementRequestOrderCommand command) {
        var order = deliverySettlementRequestService.createOrder(command);
        return deliverySettlementRequestConverter.toOrderDto(order);
    }

    @Operation(summary = "提交结算单")
    @PostMapping("deliverySettlement.submitOrder")
    public SettlementRequestOrderDto submitOrder(@Parameter(description = "结算单ID") @RequestParam Long orderId) {
        var order = deliverySettlementRequestService.submitOrder(orderId);
        return deliverySettlementRequestConverter.toOrderDto(order);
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
        var settlement = deliverySettlementRequestService.complete(settlementId);
        return deliverySettlementRequestConverter.toDto(settlement);
    }

    @Operation(summary = "回退结算")
    @PostMapping("deliverySettlement.rollback")
    public DeliverySettlementDto rollback(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var settlement = deliverySettlementRequestService.rollback(settlementId);
        return deliverySettlementRequestConverter.toDto(settlement);
    }

    @Operation(summary = "保存结算单明细")
    @PostMapping("deliverySettlement.saveOrderItems")
    public void saveOrderItems(@Valid @RequestBody SettlementRequestOrderItemsCommand command) {
        deliverySettlementRequestService.saveOrderItems(command);
    }

    @Operation(summary = "更新其他费用结算状态")
    @PostMapping("deliverySettlement.updateOtherFeeSettled")
    @Deprecated
    public void updateOtherFeeSettled(@Valid @RequestBody OtherFeeSettledCommand command) {
        deliverySettlementRequestService.updateOtherFeeSettled(command);
    }

    @Operation(summary = "查询结算关联的大货订单列表")
    @GetMapping("deliverySettlement.bulkOrders")
    public List<BulkOrderVo> bulkOrders(@Parameter(description = "结算需求ID") @RequestParam Long settlementId) {
        var bulkOrderIds = deliverySettlementRequestService.getSettlementBulkOrderIds(settlementId);
        return deliverySettlementRequestConverter.toBulkOrderVo(bulkOrderIds);
    }

}
