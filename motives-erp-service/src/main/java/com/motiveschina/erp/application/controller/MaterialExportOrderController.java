package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddMaterialFromContractCommand;
import com.motiveschina.erp.application.model.command.AddMaterialFromImportCommand;
import com.motiveschina.erp.application.model.command.CreateBookingFromBulkShipmentOrderCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialExportCommand;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.AvailableImportDto;
import com.motiveschina.erp.application.model.dto.MaterialExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPackingDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialExportDto;
import com.motiveschina.erp.application.model.dto.ShipmentBookingDto;
import com.motiveschina.erp.application.model.query.BulkShipmentOrderQuery;
import com.motiveschina.erp.application.service.MaterialExportOrderService;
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
@Tag(name = "物料出口单", description = "物料出口单查询、创建、保存接口")
@RequiredArgsConstructor
public class MaterialExportOrderController {

    private final MaterialExportOrderService materialExportOrderService;

    @Operation(summary = "搜索物料出口单")
    @GetMapping("materialExportOrder.search")
    public List<MaterialExportOrderDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return materialExportOrderService.search(keyword);
    }

    @Operation(summary = "根据ID获取物料出口单")
    @GetMapping("materialExportOrder.getById")
    public Optional<MaterialExportOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(materialExportOrderService.getById(id));
    }

    @Operation(summary = "分页查询物料出口单")
    @GetMapping("materialExportOrder.query")
    public PageResult<MaterialExportOrderDto> query(@ParameterObject BulkShipmentOrderQuery query, @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = materialExportOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存物料出口单")
    @PostMapping("materialExportOrder.save")
    public MaterialExportOrderDto save(@RequestBody MaterialExportOrderDto dto) {
        return materialExportOrderService.save(dto);
    }

    @Operation(summary = "删除物料出口单")
    @PostMapping("materialExportOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long orderId) {
        materialExportOrderService.delete(orderId);
    }

    @Operation(summary = "完成出口单")
    @PostMapping("materialExportOrder.complete")
    public MaterialExportOrderDto complete(@Parameter(description = "ID") @RequestParam Long id) {
        return materialExportOrderService.complete(id);
    }

    @Operation(summary = "撤销出口单")
    @PostMapping("materialExportOrder.revoke")
    public MaterialExportOrderDto revoke(@Parameter(description = "ID") @RequestParam Long orderId) {
        return materialExportOrderService.revoke(orderId);
    }

    @Operation(summary = "从采购合同添加物料出货")
    @PostMapping("materialExportOrder.addMaterialsFromContract")
    public List<MaterialExportDto> addMaterialsFromContract(@RequestBody AddMaterialFromContractCommand command) {
        return materialExportOrderService.addMaterialsFromContract(command);
    }

    @Operation(summary = "从进口物料添加复出口")
    @PostMapping("materialExportOrder.addMaterialsFromImport")
    public List<MaterialExportDto> addMaterialsFromImport(@RequestBody AddMaterialFromImportCommand command) {
        return materialExportOrderService.addMaterialsFromImport(command);
    }

    @Operation(summary = "移除物料出货")
    @PostMapping("materialExportOrder.removeMaterial")
    public void removeMaterial(@Parameter(description = "物料出货ID") @RequestParam Long materialExportId) {
        materialExportOrderService.removeMaterial(materialExportId);
    }

    @Operation(summary = "查询物料出货列表")
    @GetMapping("materialExportOrder.listMaterials")
    public List<MaterialExportDto> listMaterials(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return materialExportOrderService.listMaterials(orderId);
    }

    @Operation(summary = "更新物料出货信息")
    @PostMapping("materialExportOrder.updateMaterialExports")
    public MaterialExportDto updateMaterialExports(@RequestBody UpdateMaterialExportCommand command) {
        return materialExportOrderService.updateMaterialExports(command);
    }

    @Operation(summary = "关务分配手册项号")
    @PostMapping("materialExportOrder.updateMaterialCustoms")
    public MaterialExportDto updateMaterialCustoms(@Parameter(description = "物料出货ID") @RequestParam Long materialExportId, @Parameter(description = "手册ID") @RequestParam Long emlHeadId, @Parameter(description = "手册项号") @RequestParam Integer emlItemNo) {
        return materialExportOrderService.updateMaterialCustoms(materialExportId, emlHeadId, emlItemNo);
    }

    @Operation(summary = "查询可复出口的进口物料列表")
    @GetMapping("materialExportOrder.listAvailableImports")
    public List<AvailableImportDto> listAvailableImports() {
        return materialExportOrderService.listAvailableImports();
    }

    @Operation(summary = "保存物料装箱明细")
    @PostMapping("materialExportOrder.saveGoods")
    public List<MaterialPackingDto> saveGoods(@Parameter(description = "出口单ID") @RequestParam Long orderId, @RequestBody List<MaterialPackingDto> goods) {
        return materialExportOrderService.saveGoods(orderId, goods);
    }

    @Operation(summary = "创建订舱委托")
    @PostMapping("materialExportOrder.createBooking")
    public ShipmentBookingDto createBooking(@RequestBody CreateBookingFromBulkShipmentOrderCommand command) {
        return materialExportOrderService.createBooking(command.getBulkShipmentOrderId(), command);
    }

    @Operation(summary = "申请报关")
    @PostMapping("materialExportOrder.applyForCustoms")
    public ExportOrderDto applyForCustoms(@Parameter(description = "ID") @RequestParam Long id) {
        return materialExportOrderService.applyForCustoms(id);
    }

    @Operation(summary = "生成收料单")
    @PostMapping("materialExportOrder.generateReceipts")
    public List<MaterialReceiptDto> generateReceipts(@Parameter(description = "出口单ID") @RequestParam Long id) {
        return materialExportOrderService.generateReceipts(id);
    }
}
