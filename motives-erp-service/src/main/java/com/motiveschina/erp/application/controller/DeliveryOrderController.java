package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryOrderConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.model.command.DeliveryOrderCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderBudgetDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderDto;
import com.motiveschina.erp.application.model.dto.DeliveryOrderItemDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryOrderQuery;
import com.motiveschina.erp.application.service.DeliveryOrderService;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "货运单管理", description = "货运单的管理接口")
@RequiredArgsConstructor
public class DeliveryOrderController {

    private final DeliveryOrderService deliveryOrderService;
    private final DeliveryOrderConverter deliveryOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;

    @Operation(summary = "创建货运单")
    @PostMapping("deliveryOrder.create")
    public DeliveryOrderDto create(@Valid @RequestBody DeliveryOrderCreateCommand command) {
        var order = deliveryOrderService.create(command);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "保存货运单基本信息")
    @PostMapping("deliveryOrder.save")
    public DeliveryOrderDto save(@Valid @RequestBody DeliveryOrderDto dto) {
        var order = deliveryOrderService.save(dto);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "根据ID获取货运单")
    @GetMapping("deliveryOrder.getById")
    public java.util.Optional<DeliveryOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryOrderConverter.toDto(id);
    }

    @Operation(summary = "分页查询货运单")
    @GetMapping("deliveryOrder.query")
    public PageResult<DeliveryOrderDto> query(@ParameterObject DeliveryOrderQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(deliveryOrderConverter::toDto);
    }

    @Operation(summary = "提交货运单")
    @PostMapping("deliveryOrder.submit")
    public DeliveryOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.submit(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "撤销货运单")
    @PostMapping("deliveryOrder.revoke")
    public DeliveryOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.revoke(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "标记已订舱")
    @PostMapping("deliveryOrder.markBooked")
    public DeliveryOrderDto markBooked(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.markBooked(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "标记已齐货")
    @PostMapping("deliveryOrder.markCargoReady")
    public DeliveryOrderDto markCargoReady(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.markCargoReady(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "标记已出运")
    @PostMapping("deliveryOrder.markShipped")
    public DeliveryOrderDto markShipped(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.markShipped(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "标记已送达")
    @PostMapping("deliveryOrder.markDelivered")
    public DeliveryOrderDto markDelivered(@Parameter(description = "ID") @RequestParam Long id) {
        var order = deliveryOrderService.markDelivered(id);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "添加一条出运明细")
    @PostMapping("deliveryOrder.addItem")
    public DeliveryOrderDto addItem(@Parameter(description = "货运单ID") @RequestParam Long orderId) {
        var order = deliveryOrderService.addItem(orderId);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "可选大货出运单列表（用于添加出运明细）")
    @GetMapping("deliveryOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "货运单ID") @RequestParam Long orderId) {
        var list = deliveryOrderService.listAvailableBulkShipments(orderId);
        return list.stream().map(bulkShipmentConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "添加大货出运单为出运明细")
    @PostMapping("deliveryOrder.addBulkShipments")
    public DeliveryOrderDto addBulkShipments(@Parameter(description = "货运单ID") @RequestParam Long orderId,
                                             @RequestBody List<Long> bulkShipmentIds) {
        var order = deliveryOrderService.addBulkShipments(orderId, bulkShipmentIds);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "可选出运申请列表（用于添加出运明细）")
    @GetMapping("deliveryOrder.listAvailableDeliveryRequests")
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(@Parameter(description = "货运单ID") @RequestParam Long orderId) {
        var list = deliveryOrderService.listAvailableDeliveryRequests(orderId);
        return list.stream().map(deliveryRequestConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "添加出运申请为出运明细（同时记录大货出运与出运单关联）")
    @PostMapping("deliveryOrder.addDeliveryRequests")
    public DeliveryOrderDto addDeliveryRequests(@Parameter(description = "货运单ID") @RequestParam Long orderId,
                                               @RequestBody List<Long> deliveryRequestIds) {
        var order = deliveryOrderService.addDeliveryRequests(orderId, deliveryRequestIds);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "删除出运明细")
    @PostMapping("deliveryOrder.removeItems")
    public DeliveryOrderDto removeItems(@Parameter(description = "货运单ID") @RequestParam Long orderId,
                                        @RequestBody List<Long> itemIds) {
        var order = deliveryOrderService.removeItems(orderId, itemIds);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "批量更新出运明细")
    @PostMapping("deliveryOrder.updateItems")
    public DeliveryOrderDto updateItems(@Parameter(description = "货运单ID") @RequestParam Long orderId,
                                        @Valid @RequestBody List<DeliveryOrderItemDto> itemDtos) {
        var order = deliveryOrderService.updateItems(orderId, itemDtos);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "批量更新预计费用")
    @PostMapping("deliveryOrder.updateBudgets")
    public DeliveryOrderDto updateBudgets(@Parameter(description = "货运单ID") @RequestParam Long orderId,
                                         @Valid @RequestBody List<DeliveryOrderBudgetDto> budgetDtos) {
        var order = deliveryOrderService.updateBudgets(orderId, budgetDtos);
        return deliveryOrderConverter.toDto(order);
    }

    @Operation(summary = "删除货运单")
    @PostMapping("deliveryOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        deliveryOrderService.delete(id);
    }
}
