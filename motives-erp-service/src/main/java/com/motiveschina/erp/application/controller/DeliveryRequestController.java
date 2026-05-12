package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.DeliveryRequestQuery;
import com.motiveschina.erp.application.service.DeliveryRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "出运委托", description = "出运委托查询、创建、保存接口")
@RequiredArgsConstructor
public class DeliveryRequestController {

    private final DeliveryRequestService deliveryRequestService;

    @Operation(summary = "根据ID获取出运委托")
    @GetMapping("deliveryRequest.getById")
    public Optional<DeliveryRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return deliveryRequestService.getById(id);
    }

    @Operation(summary = "分页查询出运委托")
    @GetMapping("deliveryRequest.query")
    public PageResult<DeliveryRequestDto> query(@ParameterObject DeliveryRequestQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = deliveryRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存出运委托（新建或更新，不含走货计划）")
    @PostMapping("deliveryRequest.save")
    public DeliveryRequestDto save(@RequestBody DeliveryRequestDto dto) {
        return deliveryRequestService.save(dto);
    }

    @Operation(summary = "添加走货计划到出运委托")
    @PostMapping("deliveryRequest.addBulks")
    public DeliveryRequestDto addBulks(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                       @RequestBody List<Long> bulkShipmentIds) {
        return deliveryRequestService.addBulks(requestId, bulkShipmentIds);
    }

    @Operation(summary = "从出运委托移除走货计划")
    @PostMapping("deliveryRequest.removeBulk")
    public DeliveryRequestDto removeBulk(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                         @Parameter(description = "走货计划ID") @RequestParam Long bulkShipmentId) {
        return deliveryRequestService.removeBulk(requestId, bulkShipmentId);
    }

    @Operation(summary = "提交出运委托（草稿→待受理）")
    @PostMapping("deliveryRequest.submit")
    public DeliveryRequestDto submit(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.submit(requestId);
    }

    @Operation(summary = "删除出运委托（仅草稿可删）")
    @PostMapping("deliveryRequest.delete")
    public void delete(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        deliveryRequestService.delete(requestId);
    }

    @Operation(summary = "撤销出运委托（待受理→草稿）")
    @PostMapping("deliveryRequest.revoke")
    public DeliveryRequestDto revoke(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.revoke(requestId);
    }

    @Operation(summary = "出运委托下的大货列表（走货计划明细）")
    @GetMapping("deliveryRequest.listBulks")
    public List<BulkShipmentDto> listBulks(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.listBulks(requestId);
    }

    @Operation(summary = "可添加的走货计划（与委托同客户、草稿且未加入本委托）")
    @GetMapping("deliveryRequest.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.listAvailableBulkShipments(requestId);
    }

    @Operation(summary = "仅更新实际箱号（不受出运委托状态限制）")
    @PostMapping("deliveryRequest.updateActualPackingNo")
    public DeliveryRequestDto updateActualPackingNo(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                                    @Parameter(description = "实际箱号") @RequestParam(required = false) String actualPackingNo) {
        return deliveryRequestService.updateActualPackingNo(requestId, actualPackingNo);
    }

    @Operation(summary = "添加采购物料到出运委托（物料类型委托）")
    @PostMapping("deliveryRequest.addMaterials")
    public DeliveryRequestDto addMaterials(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                          @RequestBody List<Long> purchaseScheduleIds) {
        return deliveryRequestService.addMaterials(requestId, purchaseScheduleIds);
    }

    @Operation(summary = "从出运委托移除物料出运")
    @PostMapping("deliveryRequest.removeMaterial")
    public DeliveryRequestDto removeMaterial(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                            @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return deliveryRequestService.removeMaterial(requestId, materialShipmentId);
    }

    @Operation(summary = "出运委托下的物料出运列表")
    @GetMapping("deliveryRequest.listMaterials")
    public List<MaterialShipmentDto> listMaterials(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.listMaterials(requestId);
    }

    @Operation(summary = "可添加的收料条目（已生效、未完成出运）")
    @GetMapping("deliveryRequest.listAvailableReceiptItems")
    public List<MaterialBatchDto> listAvailableReceiptItems(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.listAvailableReceiptItems(requestId);
    }

    @Operation(summary = "批量更新物料出运（出运数量）")
    @PostMapping("deliveryRequest.updateMaterialShipment")
    public DeliveryRequestDto updateMaterialShipment(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                                    @RequestBody List<MaterialShipmentDto> list) {
        return deliveryRequestService.updateMaterialShipment(requestId, list);
    }

    @Operation(summary = "批量更新走货计划（品牌/境内货源地）")
    @PostMapping("deliveryRequest.updateBulkShipments")
    public DeliveryRequestDto updateBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long requestId,
                                                  @RequestBody List<BulkShipmentDto> list) {
        return deliveryRequestService.updateBulkShipments(requestId, list);
    }

    @Operation(summary = "重新计算价格（成本单价、报关单价、清关单价、税率、税金）")
    @PostMapping("deliveryRequest.recalculatePrices")
    public DeliveryRequestDto recalculatePrices(@Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return deliveryRequestService.recalculatePrices(requestId);
    }
}
