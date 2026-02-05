package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.ShipmentOrderConverter;
import com.motiveschina.erp.application.model.command.ShipmentOrderCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderItemDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.application.service.ShipmentOrderService;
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
@Tag(name = "出运委托管理", description = "出运委托的管理接口")
@RequiredArgsConstructor
public class ShipmentOrderController {

    private final ShipmentOrderService shipmentOrderService;
    private final ShipmentOrderConverter shipmentOrderConverter;
    private final BulkShipmentConverter bulkShipmentConverter;

    @Operation(summary = "创建出运委托")
    @PostMapping("shipmentOrder.create")
    public ShipmentOrderDto create(@Valid @RequestBody ShipmentOrderCreateCommand command) {
        var order = shipmentOrderService.create(command);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "保存出运委托基本信息")
    @PostMapping("shipmentOrder.save")
    public ShipmentOrderDto save(@Valid @RequestBody ShipmentOrderDto dto) {
        var order = shipmentOrderService.save(dto);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "根据ID获取出运委托")
    @GetMapping("shipmentOrder.getById")
    public java.util.Optional<ShipmentOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return shipmentOrderConverter.toDto(id);
    }

    @Operation(summary = "分页查询出运委托")
    @GetMapping("shipmentOrder.query")
    public PageResult<ShipmentOrderDto> query(@ParameterObject ShipmentOrderQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = shipmentOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(shipmentOrderConverter::toDto);
    }

    @Operation(summary = "提交出运委托")
    @PostMapping("shipmentOrder.submit")
    public ShipmentOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var order = shipmentOrderService.submit(id);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "撤销出运委托")
    @PostMapping("shipmentOrder.revoke")
    public ShipmentOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var order = shipmentOrderService.revoke(id);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "添加一条出运明细")
    @PostMapping("shipmentOrder.addItem")
    public ShipmentOrderDto addItem(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        var order = shipmentOrderService.addItem(orderId);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "可选大货出运单列表（用于添加走货明细）")
    @GetMapping("shipmentOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        var list = shipmentOrderService.listAvailableBulkShipments(orderId);
        return list.stream().map(bulkShipmentConverter::toDto).collect(Collectors.toList());
    }

    @Operation(summary = "添加大货出运单为走货明细")
    @PostMapping("shipmentOrder.addBulkShipments")
    public ShipmentOrderDto addBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                            @RequestBody List<Long> bulkShipmentIds) {
        var order = shipmentOrderService.addBulkShipments(orderId, bulkShipmentIds);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "删除出运明细")
    @PostMapping("shipmentOrder.removeItems")
    public ShipmentOrderDto removeItems(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                         @RequestBody List<Long> itemIds) {
        var order = shipmentOrderService.removeItems(orderId, itemIds);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "批量更新出运明细")
    @PostMapping("shipmentOrder.updateItems")
    public ShipmentOrderDto updateItems(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                        @Valid @RequestBody List<ShipmentOrderItemDto> itemDtos) {
        var order = shipmentOrderService.updateItems(orderId, itemDtos);
        return shipmentOrderConverter.toDto(order);
    }

    @Operation(summary = "删除出运委托")
    @PostMapping("shipmentOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        shipmentOrderService.delete(id);
    }
}
