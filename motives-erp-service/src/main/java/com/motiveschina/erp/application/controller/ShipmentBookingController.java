package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.ArrangeWarehouseCommand;
import com.motiveschina.erp.application.model.command.CreateBookingFromBulkShipmentOrderCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.LogisticsFeeAllocationDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentOrderDto;
import com.motiveschina.erp.application.model.query.ShipmentBookingQuery;
import com.motiveschina.erp.application.service.ShipmentBookingService;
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
@Tag(name = "出运订舱单", description = "出运订舱单查询、创建、保存接口")
@RequiredArgsConstructor
public class ShipmentBookingController {

    private final ShipmentBookingService shipmentBookingService;

    @Operation(summary = "搜索订舱单")
    @GetMapping("shipmentBooking.search")
    public List<ShipmentBookingDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return shipmentBookingService.search(keyword);
    }

    @Operation(summary = "根据ID获取订舱单")
    @GetMapping("shipmentBooking.getById")
    public Optional<ShipmentBookingDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(shipmentBookingService.getById(id));
    }

    @Operation(summary = "分页查询订舱单")
    @GetMapping("shipmentBooking.query")
    public PageResult<ShipmentBookingDto> query(@ParameterObject ShipmentBookingQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = shipmentBookingService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存订舱单（新建或更新）")
    @PostMapping("shipmentBooking.save")
    public ShipmentBookingDto save(@RequestBody ShipmentBookingDto dto) {
        return shipmentBookingService.save(dto);
    }

    @Operation(summary = "删除订舱单")
    @PostMapping("shipmentBooking.delete")
    public void delete(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        shipmentBookingService.delete(bookingId);
    }

    @Operation(summary = "退单（→已退单）")
    @PostMapping("shipmentBooking.cancel")
    public void cancel(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        shipmentBookingService.cancel(bookingId);
    }

    @Operation(summary = "激活（已退单→待订舱）")
    @PostMapping("shipmentBooking.activate")
    public void activate(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        shipmentBookingService.activate(bookingId);
    }

    @Operation(summary = "安排进仓（待订舱→待进仓）")
    @PostMapping("shipmentBooking.arrangeWarehouse")
    public ShipmentBookingDto arrangeWarehouse(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                                @Valid @RequestBody ArrangeWarehouseCommand command) {
        return shipmentBookingService.arrangeWarehouse(bookingId, command);
    }

    @Operation(summary = "确认进仓（待进仓→已进仓）")
    @PostMapping("shipmentBooking.confirmWarehoused")
    public ShipmentBookingDto confirmWarehoused(@Parameter(description = "订舱单ID") @RequestParam Long id) {
        return shipmentBookingService.confirmWarehoused(id);
    }

    @Operation(summary = "完成（已进仓→已完成）")
    @PostMapping("shipmentBooking.complete")
    public ShipmentBookingDto complete(@Parameter(description = "订舱单ID") @RequestParam Long id) {
        return shipmentBookingService.complete(id);
    }

    @Operation(summary = "撤销（按步骤回退）")
    @PostMapping("shipmentBooking.revoke")
    public ShipmentBookingDto revoke(@Parameter(description = "订舱单ID") @RequestParam Long id) {
        return shipmentBookingService.revoke(id);
    }

    @Operation(summary = "关联出运单")
    @PostMapping("shipmentBooking.linkShipmentOrders")
    public void linkShipmentOrders(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                     @RequestBody List<Long> shipmentOrderIds) {
        shipmentBookingService.linkShipmentOrders(bookingId, shipmentOrderIds);
    }

    @Operation(summary = "取消关联出运单")
    @PostMapping("shipmentBooking.unlinkShipmentOrders")
    public void unlinkShipmentOrders(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                       @RequestBody List<Long> shipmentOrderIds) {
        shipmentBookingService.unlinkShipmentOrders(bookingId, shipmentOrderIds);
    }

    @Operation(summary = "查询可用出运单")
    @GetMapping("shipmentBooking.listAvailableShipmentOrders")
    public List<BulkShipmentOrderDto> listAvailableShipmentOrders(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        return shipmentBookingService.listAvailableShipmentOrders(bookingId);
    }

    @Operation(summary = "查询订舱单关联的出运单列表")
    @GetMapping("shipmentBooking.listShipmentOrders")
    public List<BulkShipmentOrderDto> listShipmentOrders(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        return shipmentBookingService.listShipmentOrders(bookingId);
    }

    @Operation(summary = "查询订舱单关联的成衣走货计划列表")
    @GetMapping("shipmentBooking.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        return shipmentBookingService.listBulkShipments(bookingId);
    }

    @Operation(summary = "查询订舱单费用列表")
    @GetMapping("shipmentBooking.findFees")
    public List<ShipmentFeeDto> findFees(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        return shipmentBookingService.findFees(bookingId);
    }

    @Operation(summary = "保存订舱单费用列表")
    @PostMapping("shipmentBooking.saveFees")
    public List<ShipmentFeeDto> saveFees(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                          @RequestBody List<ShipmentFeeDto> fees) {
        return shipmentBookingService.saveFees(bookingId, fees);
    }

    @Operation(summary = "添加费用")
    @PostMapping("shipmentBooking.addFee")
    public ShipmentFeeDto addFee(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                  @RequestBody ShipmentFeeDto fee) {
        return shipmentBookingService.addFee(bookingId, fee);
    }

    @Operation(summary = "删除费用")
    @PostMapping("shipmentBooking.removeFee")
    public void removeFee(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                           @Parameter(description = "费用ID") @RequestParam Long feeId) {
        shipmentBookingService.removeFee(bookingId, feeId);
    }

    @Operation(summary = "更新费用")
    @PostMapping("shipmentBooking.updateFee")
    public ShipmentFeeDto updateFee(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                     @Parameter(description = "费用ID") @RequestParam Long feeId,
                                     @RequestBody ShipmentFeeDto fee) {
        return shipmentBookingService.updateFee(bookingId, feeId, fee);
    }

    @Operation(summary = "查询物料装箱明细列表")
    @GetMapping("shipmentBooking.listMaterialPackings")
    public List<MaterialPackingDto> listMaterialPackings(@Parameter(description = "订舱单ID") @RequestParam Long bookingId) {
        return shipmentBookingService.listMaterialPackings(bookingId);
    }

    @Operation(summary = "更新物料装箱明细")
    @PostMapping("shipmentBooking.updateMaterialPacking")
    public MaterialPackingDto updateMaterialPacking(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                                     @RequestBody MaterialPackingDto dto) {
        return shipmentBookingService.updateMaterialPacking(bookingId, dto);
    }

    @Operation(summary = "批量更新物料装箱明细")
    @PostMapping("shipmentBooking.batchUpdateMaterialPackings")
    public List<MaterialPackingDto> batchUpdateMaterialPackings(@Parameter(description = "订舱单ID") @RequestParam Long bookingId,
                                                                 @RequestBody List<MaterialPackingDto> dtos) {
        return shipmentBookingService.batchUpdateMaterialPackings(bookingId, dtos);
    }

    @Operation(summary = "从出货单创建订舱委托")
    @PostMapping("shipmentBooking.createFromShipmentOrder")
    public ShipmentBookingDto createFromShipmentOrder(@Valid @RequestBody CreateBookingFromBulkShipmentOrderCommand command) {
        return shipmentBookingService.createFromShipmentOrder(command);
    }

    @Operation(summary = "设置进仓信息")
    @PostMapping("shipmentBooking.setWarehouseInfo")
    public ShipmentBookingDto setWarehouseInfo(@Parameter(description = "订舱单ID") @RequestParam Long id,
                                                @Valid @RequestBody ArrangeWarehouseCommand command) {
        return shipmentBookingService.setWarehouseInfo(id, command);
    }

    @Operation(summary = "费用分摊")
    @PostMapping("shipmentBooking.allocateFees")
    public void allocateFees(@Parameter(description = "订舱单ID") @RequestParam Long id) {
        shipmentBookingService.allocateFees(id);
    }

    @Operation(summary = "查询费用分摊明细")
    @GetMapping("shipmentBooking.listFeeAllocations")
    public List<LogisticsFeeAllocationDto> listFeeAllocations(@Parameter(description = "订舱单ID") @RequestParam Long id) {
        return shipmentBookingService.listFeeAllocations(id);
    }
}
