package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddMaterialFromContractCommand;
import com.motiveschina.erp.application.model.command.AddMaterialFromImportCommand;
import com.motiveschina.erp.application.model.command.CreateExportOrderFromShipmentOrderCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialShipmentCommand;
import com.motiveschina.erp.application.model.dto.AvailableImportDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.application.service.ShipmentOrderService;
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
@Tag(name = "出货单", description = "出货单查询、创建、保存接口")
@RequiredArgsConstructor
public class ShipmentOrderController {

    private final ShipmentOrderService shipmentOrderService;

    @Operation(summary = "搜索出货单")
    @GetMapping("shipmentOrder.search")
    public List<ShipmentOrderDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return shipmentOrderService.search(keyword);
    }

    @Operation(summary = "根据ID获取出货单")
    @GetMapping("shipmentOrder.getById")
    public Optional<ShipmentOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(shipmentOrderService.getById(id));
    }

    @Operation(summary = "分页查询出货单")
    @GetMapping("shipmentOrder.query")
    public PageResult<ShipmentOrderDto> query(@ParameterObject ShipmentOrderQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = shipmentOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存出货单（新建或更新）")
    @PostMapping("shipmentOrder.save")
    public ShipmentOrderDto save(@RequestBody ShipmentOrderDto dto) {
        return shipmentOrderService.save(dto);
    }

    @Operation(summary = "删除出货单")
    @PostMapping("shipmentOrder.delete")
    public void delete(@Parameter(description = "出货单ID") @RequestParam Long orderId) {
        shipmentOrderService.delete(orderId);
    }

    @Operation(summary = "批量保存物料装箱明细")
    @PostMapping("shipmentOrder.saveGoods")
    public List<MaterialPackingDto> saveGoods(@Parameter(description = "出货单ID") @RequestParam Long orderId,
                                                  @RequestBody List<MaterialPackingDto> goods) {
        return shipmentOrderService.saveGoods(orderId, goods);
    }

    @Operation(summary = "批量删除货物明细")
    @PostMapping("shipmentOrder.deleteGoods")
    public void deleteGoods(@Parameter(description = "出货单ID") @RequestParam Long orderId,
                              @RequestBody List<Long> goodIds) {
        shipmentOrderService.deleteGoods(orderId, goodIds);
    }

    @Operation(summary = "完成出货单（出货中→已完成）")
    @PostMapping("shipmentOrder.complete")
    public ShipmentOrderDto complete(@Parameter(description = "出货单ID") @RequestParam Long id) {
        return shipmentOrderService.complete(id);
    }

    @Operation(summary = "撤销出货单（已完成→出货中）")
    @PostMapping("shipmentOrder.revoke")
    public ShipmentOrderDto revoke(@Parameter(description = "出货单ID") @RequestParam Long orderId) {
        return shipmentOrderService.revoke(orderId);
    }

    @Operation(summary = "标记商品到仓")
    @PostMapping("shipmentOrder.markGoodStocked")
    public void markGoodStocked(@Parameter(description = "商品明细ID") @RequestParam Long goodId,
                                 @Parameter(description = "是否已到仓") @RequestParam Boolean isStocked) {
        shipmentOrderService.markGoodStocked(goodId, isStocked);
    }

    @Operation(summary = "从采购合同添加物料出货")
    @PostMapping("shipmentOrder.addMaterialsFromContract")
    public List<MaterialShipmentDto> addMaterialsFromContract(@RequestBody AddMaterialFromContractCommand command) {
        return shipmentOrderService.addMaterialsFromContract(command);
    }

    @Operation(summary = "查询可复出口的进口物料列表")
    @GetMapping("shipmentOrder.listAvailableMaterialImports")
    public List<AvailableImportDto> listAvailableMaterialImports() {
        return shipmentOrderService.listAvailableMaterialImports();
    }

    @Operation(summary = "从进口物料添加复出口")
    @PostMapping("shipmentOrder.addMaterialsFromImport")
    public List<MaterialShipmentDto> addMaterialsFromImport(@RequestBody AddMaterialFromImportCommand command) {
        return shipmentOrderService.addMaterialsFromImport(command);
    }

    @Operation(summary = "移除物料出货")
    @PostMapping("shipmentOrder.removeMaterial")
    public void removeMaterial(@Parameter(description = "物料出货ID") @RequestParam Long materialShipmentId) {
        shipmentOrderService.removeMaterial(materialShipmentId);
    }

    @Operation(summary = "查询物料出货列表")
    @GetMapping("shipmentOrder.listMaterials")
    public List<MaterialShipmentDto> listMaterials(@Parameter(description = "出货单ID") @RequestParam Long shipmentOrderId) {
        return shipmentOrderService.listMaterials(shipmentOrderId);
    }

    @Operation(summary = "更新物料出货信息")
    @PostMapping("shipmentOrder.updateMaterialExports")
    public MaterialShipmentDto updateMaterialExports(@RequestBody UpdateMaterialShipmentCommand command) {
        return shipmentOrderService.updateMaterialExports(command);
    }

    @Operation(summary = "从出货单创建出口单")
    @PostMapping("shipment-orders/{id}/export-order")
    public ExportOrderDto createExportOrder(@Parameter(description = "出货单ID") @PathVariable Long id,
                                             @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        var command = new CreateExportOrderFromShipmentOrderCommand();
        command.setRemark(remark);
        return shipmentOrderService.createExportOrder(id, command);
    }

    @Operation(summary = "查询关联的大货出货列表")
    @GetMapping("shipmentOrder.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "出货单ID") @RequestParam Long shipmentOrderId) {
        return shipmentOrderService.listBulkShipments(shipmentOrderId);
    }

    @Operation(summary = "查询可添加的走货计划列表")
    @GetMapping("shipmentOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出货单ID") @RequestParam Long shipmentOrderId) {
        return shipmentOrderService.listAvailableBulkShipments(shipmentOrderId);
    }

    @Operation(summary = "批量添加走货计划")
    @PostMapping("shipmentOrder.addBulkShipments")
    public ShipmentOrderDto addBulkShipments(@Parameter(description = "出货单ID") @RequestParam Long shipmentOrderId,
                                              @RequestBody List<Long> bulkIds) {
        return shipmentOrderService.addBulkShipments(shipmentOrderId, bulkIds);
    }

    @Operation(summary = "移除走货计划")
    @PostMapping("shipmentOrder.removeBulkShipment")
    public ShipmentOrderDto removeBulkShipment(@Parameter(description = "出货单ID") @RequestParam Long shipmentOrderId,
                                                @Parameter(description = "走货计划ID") @RequestParam Long bulkId) {
        return shipmentOrderService.removeBulkShipment(shipmentOrderId, bulkId);
    }

    @Operation(summary = "从出货单生成物料收料单")
    @PostMapping("shipmentOrder.generateReceipts")
    public List<MaterialReceiptDto> generateReceipts(@Parameter(description = "出货单ID") @RequestParam Long id) {
        return shipmentOrderService.generateReceiptsFromShipment(id);
    }
}
