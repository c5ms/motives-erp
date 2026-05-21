package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.dto.MissingDeclarationElementDto;
import com.motiveschina.erp.application.model.command.FillDeclarationElementCommand;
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
import java.util.Optional;

@RestController
@Tag(name = "出运委托", description = "出运委托查询、创建、保存接口")
@RequiredArgsConstructor
public class ShipmentOrderController {

    private final ShipmentOrderService shipmentOrderService;

    @Operation(summary = "根据ID获取出运委托")
    @GetMapping("shipmentOrder.getById")
    public Optional<ShipmentOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return shipmentOrderService.getById(id);
    }

    @Operation(summary = "分页查询出运委托")
    @GetMapping("shipmentOrder.query")
    public PageResult<ShipmentOrderDto> query(@ParameterObject ShipmentOrderQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = shipmentOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存出运委托（新建或更新，不含走货计划）")
    @PostMapping("shipmentOrder.save")
    public ShipmentOrderDto save(@RequestBody ShipmentOrderDto dto) {
        return shipmentOrderService.save(dto);
    }

    @Operation(summary = "添加走货计划到出运委托")
    @PostMapping("shipmentOrder.addBulks")
    public ShipmentOrderDto addBulks(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                       @RequestBody List<Long> bulkShipmentIds) {
        return shipmentOrderService.addBulks(orderId, bulkShipmentIds);
    }

    @Operation(summary = "从出运委托移除走货计划")
    @PostMapping("shipmentOrder.removeBulk")
    public ShipmentOrderDto removeBulk(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                         @Parameter(description = "走货计划ID") @RequestParam Long bulkShipmentId) {
        return shipmentOrderService.removeBulk(orderId, bulkShipmentId);
    }

    @Operation(summary = "提交出运委托（草稿→待受理）")
    @PostMapping("shipmentOrder.submit")
    public ShipmentOrderDto submit(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.submit(orderId);
    }

    @Operation(summary = "删除出运委托（仅草稿可删）")
    @PostMapping("shipmentOrder.delete")
    public void delete(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        shipmentOrderService.delete(orderId);
    }

    @Operation(summary = "撤销出运委托（待受理→草稿）")
    @PostMapping("shipmentOrder.revoke")
    public ShipmentOrderDto revoke(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.revoke(orderId);
    }

    @Operation(summary = "出运委托下的大货列表（走货计划明细）")
    @GetMapping("shipmentOrder.listBulks")
    public List<BulkShipmentDto> listBulks(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.listBulks(orderId);
    }

    @Operation(summary = "可添加的走货计划（与委托同客户、草稿且未加入本委托）")
    @GetMapping("shipmentOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.listAvailableBulkShipments(orderId);
    }

    @Operation(summary = "仅更新实际箱号（不受出运委托状态限制）")
    @PostMapping("shipmentOrder.updateActualPackingNo")
    public ShipmentOrderDto updateActualPackingNo(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                                    @Parameter(description = "实际箱号") @RequestParam(required = false) String actualPackingNo) {
        return shipmentOrderService.updateActualPackingNo(orderId, actualPackingNo);
    }

    @Operation(summary = "添加采购物料到出运委托（物料类型委托）")
    @PostMapping("shipmentOrder.addMaterials")
    public ShipmentOrderDto addMaterials(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                          @RequestBody List<Long> purchaseScheduleIds) {
        return shipmentOrderService.addMaterials(orderId, purchaseScheduleIds);
    }

    @Operation(summary = "从出运委托移除物料出运")
    @PostMapping("shipmentOrder.removeMaterial")
    public ShipmentOrderDto removeMaterial(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                            @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return shipmentOrderService.removeMaterial(orderId, materialShipmentId);
    }

    @Operation(summary = "出运委托下的物料出运列表")
    @GetMapping("shipmentOrder.listMaterials")
    public List<MaterialShipmentDto> listMaterials(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.listMaterials(orderId);
    }

    @Operation(summary = "可添加的收料条目（已生效、未完成出运）")
    @GetMapping("shipmentOrder.listAvailableReceiptItems")
    public List<MaterialBatchDto> listAvailableReceiptItems(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.listAvailableReceiptItems(orderId);
    }

    @Operation(summary = "批量更新物料出运（出运数量）")
    @PostMapping("shipmentOrder.updateMaterialShipment")
    public ShipmentOrderDto updateMaterialShipment(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                                    @RequestBody List<MaterialShipmentDto> list) {
        return shipmentOrderService.updateMaterialShipment(orderId, list);
    }

    @Operation(summary = "批量更新走货计划（品牌/境内货源地）")
    @PostMapping("shipmentOrder.updateBulkShipments")
    public ShipmentOrderDto updateBulkShipments(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                                                  @RequestBody List<BulkShipmentDto> list) {
        return shipmentOrderService.updateBulkShipments(orderId, list);
    }

    @Operation(summary = "获取缺失报关信息的款式/物料列表")
    @GetMapping("shipmentOrder.getMissingElements")
    public List<MissingDeclarationElementDto> getMissingElements(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.getMissingElements(orderId);
    }

    @Operation(summary = "获取报关要素列表")
    @GetMapping("shipmentOrder.getDeclarationElements")
    public List<MissingDeclarationElementDto> getDeclarationElements(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.getDeclarationElements(orderId);
    }

    @Operation(summary = "更新报关要素")
    @PostMapping("shipmentOrder.updateElements")
    public void updateElements(@Parameter(description = "出运委托ID") @RequestParam Long orderId,
                               @Valid @RequestBody List<FillDeclarationElementCommand> commands) {
        shipmentOrderService.updateElements(orderId, commands);
    }

    @Operation(summary = "重新计算物料价格（成本单价、报关单价、清关单价、税率、税金）")
    @PostMapping("shipmentOrder.recalculatePrices")
    public ShipmentOrderDto recalculatePrices(@Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return shipmentOrderService.recalculatePrices(orderId);
    }
}
