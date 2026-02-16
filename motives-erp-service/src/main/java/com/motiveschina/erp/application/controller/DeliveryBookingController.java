package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkShipmentConverter;
import com.motiveschina.erp.application.converter.DeliveryBookingConverter;
import com.motiveschina.erp.application.converter.DeliveryRequestConverter;
import com.motiveschina.erp.application.model.command.DeliveryBookingCreateCommand;
import com.motiveschina.erp.application.model.command.DeliveryBookingMarkBookedCommand;
import com.motiveschina.erp.application.model.command.DeliveryBookingMarkCargoReadyCommand;
import com.motiveschina.erp.application.model.command.DeliveryBookingMarkDeliveredCommand;
import com.motiveschina.erp.application.model.command.DeliveryBookingMarkShippedCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingDto;
import com.motiveschina.erp.application.model.dto.DeliveryBookingFeeDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.service.DeliveryBookingService;
import com.motiveschina.erp.domain.delivery.booking.DeliveryBookingRepository;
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
@Tag(name = "出运订舱", description = "订舱管理接口")
@RequiredArgsConstructor
public class DeliveryBookingController {

    private final DeliveryBookingService deliveryBookingService;
    private final DeliveryBookingConverter deliveryBookingConverter;
    private final DeliveryRequestConverter deliveryRequestConverter;
    private final BulkShipmentConverter bulkShipmentConverter;
    private final DeliveryBookingRepository deliveryBookingRepository;

    @Operation(summary = "创建订舱")
    @PostMapping("deliveryBooking.create")
    public DeliveryBookingDto create(@Valid @RequestBody DeliveryBookingCreateCommand command) {
        var booking = deliveryBookingService.create(command);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "保存订舱基本信息")
    @PostMapping("deliveryBooking.save")
    public DeliveryBookingDto save(@Valid @RequestBody DeliveryBookingDto dto) {
        var booking = deliveryBookingService.save(dto);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "根据ID获取订舱")
    @GetMapping("deliveryBooking.getById")
    public java.util.Optional<DeliveryBookingDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryBookingRepository.findById(id).map(deliveryBookingConverter::toDto);
    }

    @Operation(summary = "分页查询订舱")
    @GetMapping("deliveryBooking.query")
    public PageResult<DeliveryBookingDto> query(@ParameterObject DeliveryBookingQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryBookingService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements())
            .map(deliveryBookingConverter::toDto);
    }

    @Operation(summary = "提交订舱")
    @PostMapping("deliveryBooking.submit")
    public DeliveryBookingDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var booking = deliveryBookingService.submit(id);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "撤销订舱")
    @PostMapping("deliveryBooking.revoke")
    public DeliveryBookingDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var booking = deliveryBookingService.revoke(id);
        return deliveryBookingConverter.toDto(booking);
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
        var booking = deliveryBookingService.addDeliveryRequests(bookingId, deliveryRequestIds);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "移除出运委托")
    @PostMapping("deliveryBooking.removeDeliveryRequests")
    public DeliveryBookingDto removeDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                                     @RequestBody List<Long> requestIds) {
        var booking = deliveryBookingService.removeDeliveryRequests(bookingId, requestIds);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "已关联的出运委托列表")
    @GetMapping("deliveryBooking.listBoundDeliveryRequests")
    public List<DeliveryRequestDto> listBoundDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listBoundDeliveryRequests(bookingId).stream()
            .map(deliveryRequestConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "可添加的出运委托列表")
    @GetMapping("deliveryBooking.listAvailableDeliveryRequests")
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listAvailableDeliveryRequests(bookingId).stream()
            .map(deliveryRequestConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "订舱下的大货出运列表")
    @GetMapping("deliveryBooking.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listBulkShipments(bookingId).stream()
            .map(bulkShipmentConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "更新订舱费用预计")
    @PostMapping("deliveryBooking.updateFees")
    public DeliveryBookingDto updateFees(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                         @RequestBody List<DeliveryBookingFeeDto> fees) {
        var booking = deliveryBookingService.updateFees(bookingId, fees);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "标记已订舱")
    @PostMapping("deliveryBooking.markBooked")
    public DeliveryBookingDto markBooked(@Parameter(description = "订舱ID") @RequestParam Long id,
                                         @RequestBody(required = false) DeliveryBookingMarkBookedCommand command) {
        var booking = deliveryBookingService.markBooked(id, command);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "标记已齐货")
    @PostMapping("deliveryBooking.markCargoReady")
    public DeliveryBookingDto markCargoReady(@Parameter(description = "订舱ID") @RequestParam Long id,
                                             @RequestBody(required = false) DeliveryBookingMarkCargoReadyCommand command) {
        var booking = deliveryBookingService.markCargoReady(id, command);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "标记已出运")
    @PostMapping("deliveryBooking.markShipped")
    public DeliveryBookingDto markShipped(@Parameter(description = "订舱ID") @RequestParam Long id,
                                          @RequestBody(required = false) DeliveryBookingMarkShippedCommand command) {
        var booking = deliveryBookingService.markShipped(id, command);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "标记已送达")
    @PostMapping("deliveryBooking.markDelivered")
    public DeliveryBookingDto markDelivered(@Parameter(description = "订舱ID") @RequestParam Long id,
                                           @RequestBody(required = false) DeliveryBookingMarkDeliveredCommand command) {
        var booking = deliveryBookingService.markDelivered(id, command);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "取消订舱")
    @PostMapping("deliveryBooking.cancelBooked")
    public DeliveryBookingDto cancelBooked(@Parameter(description = "订舱ID") @RequestParam Long id) {
        var booking = deliveryBookingService.cancelBooked(id);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "取消齐货")
    @PostMapping("deliveryBooking.cancelCargoReady")
    public DeliveryBookingDto cancelCargoReady(@Parameter(description = "订舱ID") @RequestParam Long id) {
        var booking = deliveryBookingService.cancelCargoReady(id);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "取消出运")
    @PostMapping("deliveryBooking.cancelShipped")
    public DeliveryBookingDto cancelShipped(@Parameter(description = "订舱ID") @RequestParam Long id) {
        var booking = deliveryBookingService.cancelShipped(id);
        return deliveryBookingConverter.toDto(booking);
    }

    @Operation(summary = "取消送达")
    @PostMapping("deliveryBooking.cancelDelivered")
    public DeliveryBookingDto cancelDelivered(@Parameter(description = "订舱ID") @RequestParam Long id) {
        var booking = deliveryBookingService.cancelDelivered(id);
        return deliveryBookingConverter.toDto(booking);
    }
}
