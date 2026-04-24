package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.*;
import com.motiveschina.erp.application.model.dto.*;
import com.motiveschina.erp.application.model.query.DeliveryBookingQuery;
import com.motiveschina.erp.application.model.vo.MarkupProfitRateChangeCheckResult;
import com.motiveschina.erp.application.service.DeliveryBookingService;
import com.motiveschina.erp.domain.customs.DeclarationElementType;
import com.motiveschina.erp.framework.core.PageResult;
import com.motiveschina.erp.framework.web.Download;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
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
    public DeliveryBookingDto submit(@Parameter(description = "ID") @RequestParam Long id,
                                      @Parameter(description = "强制提交（跳过系数变化检查）") @RequestParam(defaultValue = "false") Boolean force) {
        return deliveryBookingService.submit(id, force);
    }

    @Operation(summary = "提交前检查成本率+汇率变化情况")
    @GetMapping("deliveryBooking.checkBeforeSubmit")
    public MarkupProfitRateChangeCheckResult checkBeforeSubmit(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryBookingService.checkBeforeSubmit(id);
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
    public List<MaterialPurchaseShipmentDto> listMaterialShipments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listMaterialShipments(bookingId);
    }

    @Operation(summary = "订舱单据列表")
    @GetMapping("deliveryBooking.listDocuments")
    public List<DeliveryBookingFileDto> listDocuments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listDocuments(bookingId);
    }

    @Operation(summary = "生成订舱单据")
    @PostMapping("deliveryBooking.generateDocuments")
    public List<DeliveryBookingFileDto> generateDocuments(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.generateDocuments(bookingId);
    }

    @Operation(summary = "导出订舱单据")
    @GetMapping(value = "deliveryBooking.exportDocument", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Download exportDocument(@Parameter(description = "单据ID") @RequestParam Long id) throws IOException {
        var result = deliveryBookingService.exportDocument(id);
        return Download.of(result.filename(), new ByteArrayInputStream(result.bytes()))
            .setContentLength((long) result.bytes().length);
    }

    @Operation(summary = "更新订舱费用预计")
    @PostMapping("deliveryBooking.updateFees")
    public DeliveryBookingDto updateFees(@Parameter(description = "订舱ID") @RequestParam Long bookingId,
                                         @RequestBody List<DeliveryBookingFeeDto> fees) {
        return deliveryBookingService.updateFees(bookingId, fees);
    }

    @Operation(summary = "标记已订舱")
    @PostMapping("deliveryBooking.markBooked")
    public DeliveryBookingDto markBooked(@Parameter(description = "订舱ID") @RequestParam Long id,
                                         @RequestBody(required = false) DeliveryBookingMarkBookedCommand command) {
        return deliveryBookingService.markBooked(id, command);
    }

    @Operation(summary = "标记已齐货")
    @PostMapping("deliveryBooking.markCargoReady")
    public DeliveryBookingDto markCargoReady(@Parameter(description = "订舱ID") @RequestParam Long id,
                                             @RequestBody(required = false) DeliveryBookingMarkCargoReadyCommand command) {
        return deliveryBookingService.markCargoReady(id, command);
    }

    @Operation(summary = "标记已出运")
    @PostMapping("deliveryBooking.markShipped")
    public DeliveryBookingDto markShipped(@Parameter(description = "订舱ID") @RequestParam Long id,
                                          @RequestBody(required = false) DeliveryBookingMarkShippedCommand command) {
        return deliveryBookingService.markShipped(id, command);
    }

    @Operation(summary = "标记已送达")
    @PostMapping("deliveryBooking.markDelivered")
    public DeliveryBookingDto markDelivered(@Parameter(description = "订舱ID") @RequestParam Long id,
                                            @RequestBody(required = false) DeliveryBookingMarkDeliveredCommand command) {
        return deliveryBookingService.markDelivered(id, command);
    }

    @Operation(summary = "取消订舱")
    @PostMapping("deliveryBooking.cancelBooked")
    public DeliveryBookingDto cancelBooked(@Parameter(description = "订舱ID") @RequestParam Long id) {
        return deliveryBookingService.cancelBooked(id);
    }

    @Operation(summary = "取消齐货")
    @PostMapping("deliveryBooking.cancelCargoReady")
    public DeliveryBookingDto cancelCargoReady(@Parameter(description = "订舱ID") @RequestParam Long id) {
        return deliveryBookingService.cancelCargoReady(id);
    }

    @Operation(summary = "取消出运")
    @PostMapping("deliveryBooking.cancelShipped")
    public DeliveryBookingDto cancelShipped(@Parameter(description = "订舱ID") @RequestParam Long id) {
        return deliveryBookingService.cancelShipped(id);
    }

    @Operation(summary = "取消送达")
    @PostMapping("deliveryBooking.cancelDelivered")
    public DeliveryBookingDto cancelDelivered(@Parameter(description = "订舱 ID") @RequestParam Long id) {
        return deliveryBookingService.cancelDelivered(id);
    }

    @Operation(summary = "标记物料出运到仓情况")
    @PostMapping("deliveryBooking.markMaterialShipmentStocked")
    public void markMaterialShipmentStocked(@Parameter(description = "物料出运 ID") @RequestParam Long materialPurchaseShipmentId,
                                            @RequestParam Boolean isStocked) {
        deliveryBookingService.markMaterialShipmentStocked(materialPurchaseShipmentId, isStocked);
    }

    @Operation(summary = "更新走货计划加贸手册/手册项号")
    @PostMapping("deliveryBooking.updateBulkShipmentEmlItemNo")
    public void updateBulkShipmentEmlItemNo(@Parameter(description = "走货计划 ID") @RequestParam Long bulkShipmentId,
                                            @Parameter(description = "加贸手册 ID") @RequestParam(required = false) Long emlHeadId,
                                            @Parameter(description = "手册项号") @RequestParam(required = false) Integer emlItemNo,
                                            @Parameter(description = "项号") @RequestParam(required = false) Integer itemNo) {
        deliveryBookingService.updateBulkShipmentEmlItemNo(bulkShipmentId, emlHeadId, emlItemNo, itemNo);
    }

    @Operation(summary = "更新物料出运加贸手册/手册项号")
    @PostMapping("deliveryBooking.updateMaterialShipmentEmlItemNo")
    public void updateMaterialShipmentEmlItemNo(@Parameter(description = "物料出运 ID") @RequestParam Long materialPurchaseShipmentId,
                                                @Parameter(description = "加贸手册 ID") @RequestParam(required = false) Long emlHeadId,
                                                @Parameter(description = "手册项号") @RequestParam(required = false) Integer emlItemNo,
                                                @Parameter(description = "分票标注") @RequestParam(required = false) String splitLabel,
                                                @Parameter(description = "项号") @RequestParam(required = false) Integer itemNo) {
        deliveryBookingService.updateMaterialShipmentEmlItemNo(materialPurchaseShipmentId, emlHeadId, emlItemNo, splitLabel, itemNo);
    }

    @Operation(summary = "计算费用分摊")
    @PostMapping("deliveryBooking.allocateShippingCost")
    public DeliveryBookingDto allocateShippingCost(@Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.allocateShippingCost(bookingId);
    }

    @Operation(summary = "查询费用分摊明细")
    @GetMapping("deliveryBooking.listFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listFeeAllocations(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listFeeAllocations(bookingId);
    }

    @Operation(summary = "查询出货单费用分摊明细")
    @GetMapping("deliveryBooking.listShipmentFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listShipmentFeeAllocations(
        @Parameter(description = "出货单ID") @RequestParam Long shipmentId) {
        return deliveryBookingService.listShipmentFeeAllocations(shipmentId);
    }

    @Operation(summary = "查询订舱下所有出货单的费用分摊明细")
    @GetMapping("deliveryBooking.listShipmentFeeAllocationsByBooking")
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listShipmentFeeAllocationsByBooking(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listShipmentFeeAllocationsByBooking(bookingId);
    }

    @Operation(summary = "查询物料出运费用分摊明细")
    @GetMapping("deliveryBooking.listMaterialShipmentFeeAllocations")
    public List<DeliveryBookingFeeAllocationDto> listMaterialShipmentFeeAllocations(
        @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return deliveryBookingService.listMaterialShipmentFeeAllocations(materialShipmentId);
    }

    @Operation(summary = "查询订舱下所有物料出运的费用分摊明细")
    @GetMapping("deliveryBooking.listMaterialShipmentFeeAllocationsByBooking")
    public Map<Long, List<DeliveryBookingFeeAllocationDto>> listMaterialShipmentFeeAllocationsByBooking(
        @Parameter(description = "订舱ID") @RequestParam Long bookingId) {
        return deliveryBookingService.listMaterialShipmentFeeAllocationsByBooking(bookingId);
    }

    @Operation(summary = "更新申报要素")
    @PostMapping("deliveryBooking.updateDeclarationElement")
    public void updateDeclarationElement(@Valid @RequestBody DeclarationElementUpdateCommand command) {
        deliveryBookingService.updateDeclarationElement(command);
    }

    @Operation(summary = "批量更新申报要素")
    @PostMapping("deliveryBooking.updateDeclarationElements")
    public void updateDeclarationElements(@Valid @RequestBody List<DeclarationElementUpdateCommand> commands) {
        deliveryBookingService.updateDeclarationElements(commands);
    }

    @Operation(summary = "获取最新申报要素")
    @GetMapping("deliveryBooking.getLatestDeclarationElementTemplate")
    public java.util.Optional<DeclarationElementDto> getLatestDeclarationElementTemplate(
            @Parameter(description = "类型（BULK/MATERIAL）") @RequestParam DeclarationElementType type,
            @Parameter(description = "款式ID") @RequestParam(required = false) Long styleId,
            @Parameter(description = "物料ID") @RequestParam(required = false) Long materialId) {
        return deliveryBookingService.getLatestDeclarationElementTemplate(type, styleId, materialId);
    }

    @Operation(summary = "获取订舱单据下的报关商品列表")
    @GetMapping("deliveryBooking.listDeclarationGoods")
    public List<CusDeclareGoodDto> listDeclarationGoods(@Parameter(description = "订舱单据ID") @RequestParam Long bookingFileId) {
        return deliveryBookingService.listDeclarationGoods(bookingFileId);
    }
}
