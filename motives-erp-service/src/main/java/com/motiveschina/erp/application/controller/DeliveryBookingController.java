package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.DeliveryBookingCreateCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeAllocationDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.DeliveryBookingService;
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

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "出运订舱", description = "订舱管理接口")
@RequiredArgsConstructor
public class DeliveryBookingController {

    private final DeliveryBookingService deliveryBookingService;

    @Operation(summary = "创建订舱")
    @PostMapping("deliveryBooking.create")
    public DeliveryBookingDto create(@Valid @RequestBody DeliveryBookingCreateCommand command) {
        return deliveryBookingService.create(command);
    }

    @Operation(summary = "保存订舱基本信息")
    @PostMapping("deliveryBooking.save")
    public DeliveryBookingDto save(@Valid @RequestBody DeliveryBookingDto dto) {
        return deliveryBookingService.save(dto);
    }

    @Operation(summary = "根据ID获取订舱")
    @GetMapping("deliveryBooking.getById")
    public java.util.Optional<DeliveryBookingDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryBookingService.getById(id);
    }

    @Operation(summary = "分页查询订舱")
    @GetMapping("deliveryBooking.query")
    public PageResult<DeliveryBookingDto> query(@ParameterObject DeliveryBookingQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryBookingService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "提交订舱")
    @PostMapping("deliveryBooking.submit")
    public DeliveryBookingDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryBookingService.submit(id);
    }

    @Operation(summary = "撤销订舱")
    @PostMapping("deliveryBooking.revoke")
    public DeliveryBookingDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryBookingService.revoke(id);
    }

    @Operation(summary = "删除订舱")
    @PostMapping("deliveryBooking.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        deliveryBookingService.delete(id);
    }

    @Operation(summary = "添加出运委托")
    @PostMapping("deliveryBooking.addDeliveryRequests")
    public DeliveryBookingDto addDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                                  @RequestBody List<Long> deliveryRequestIds) {
        return deliveryBookingService.addDeliveryRequests(bookingId, deliveryRequestIds);
    }

    @Operation(summary = "移除出运委托")
    @PostMapping("deliveryBooking.removeDeliveryRequests")
    public DeliveryBookingDto removeDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                                     @RequestBody List<Long> requestIds) {
        return deliveryBookingService.removeDeliveryRequests(bookingId, requestIds);
    }

    @Operation(summary = "已关联的出运委托列表")
    @GetMapping("deliveryBooking.listBoundDeliveryRequests")
    public List<DeliveryRequestDto> listBoundDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listBoundDeliveryRequests(bookingId);
    }

    @Operation(summary = "可添加的出运委托列表")
    @GetMapping("deliveryBooking.listAvailableDeliveryRequests")
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listAvailableDeliveryRequests(bookingId);
    }

    @Operation(summary = "订舱下的大货出运列表")
    @GetMapping("deliveryBooking.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listBulkShipments(bookingId);
    }

    @Operation(summary = "订舱下的物料出运列表")
    @GetMapping("deliveryBooking.listMaterialShipments")
    public List<MaterialShipmentDto> listMaterialShipments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listMaterialShipments(bookingId);
    }

    @Operation(summary = "更新订舱运输成本预计")
    @PostMapping("deliveryBooking.updateFees")
    public DeliveryBookingDto updateFees(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                         @RequestBody List<DeliveryBookingFeeDto> fees) {
        return deliveryBookingService.updateFees(bookingId, fees);
    }

    @Operation(summary = "标记物料出运到仓情况")
    @PostMapping("deliveryBooking.markMaterialShipmentStocked")
    public void markMaterialShipmentStocked(@Parameter(description = "物料出运 ID") @RequestParam Long materialShipmentId,
                                            @RequestParam Boolean isStocked) {
        deliveryBookingService.markMaterialShipmentStocked(materialShipmentId, isStocked);
    }

    @Operation(summary = "计算运输成本分摊")
    @PostMapping("deliveryBooking.allocateShippingCost")
    public DeliveryBookingDto allocateShippingCost(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.allocateShippingCost(bookingId);
    }

    @Operation(summary = "查询运输成本分摊明细")
    @GetMapping("deliveryBooking.listFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listFeeAllocations(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listFeeAllocations(bookingId);
    }

    @Operation(summary = "查询出货单运输成本分摊明细")
    @GetMapping("deliveryBooking.listShipmentFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listShipmentFeeAllocations(
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return deliveryBookingService.listShipmentFeeAllocations(shipmentId);
    }

    @Operation(summary = "查询订舱下所有出货单的运输成本分摊明细")
    @GetMapping("deliveryBooking.listShipmentFeeAllocationsByBooking")
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listShipmentFeeAllocationsByBooking(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listShipmentFeeAllocationsByBooking(bookingId);
    }

    @Operation(summary = "查询物料出运运输成本分摊明细")
    @GetMapping("deliveryBooking.listMaterialShipmentFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listMaterialShipmentFeeAllocations(
        @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return deliveryBookingService.listMaterialShipmentFeeAllocations(materialShipmentId);
    }

    @Operation(summary = "查询订舱下所有物料出运的运输成本分摊明细")
    @GetMapping("deliveryBooking.listMaterialShipmentFeeAllocationsByBooking")
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listMaterialShipmentFeeAllocationsByBooking(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listMaterialShipmentFeeAllocationsByBooking(bookingId);
    }

    @Operation(summary = "成本核算")
    @PostMapping("deliveryBooking.recalculateCosts")
    public DeliveryBookingDto recalculateCosts(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.recalculateCosts(bookingId);
    }
}
