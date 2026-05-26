package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialCustomsCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialShipmentCommand;
import com.motiveschina.erp.application.model.query.ExportOrderQuery;
import com.motiveschina.erp.application.service.ExportOrderService;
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
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "出口单", description = "出口单查询、创建、保存接口")
@RequiredArgsConstructor
public class ExportOrderController {

    private final ExportOrderService exportOrderService;

    @Operation(summary = "根据ID获取出口单")
    @GetMapping("exportOrder.getById")
    public Optional<ExportOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return exportOrderService.getById(id);
    }

    @Operation(summary = "分页查询出口单")
    @GetMapping("exportOrder.query")
    public PageResult<ExportOrderDto> query(@ParameterObject ExportOrderQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = exportOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存出口单（新建或更新，不含走货计划）")
    @PostMapping("exportOrder.save")
    public ExportOrderDto save(@RequestBody ExportOrderDto dto) {
        return exportOrderService.save(dto);
    }

    @Operation(summary = "添加走货计划到出口单")
    @PostMapping("exportOrder.addBulks")
    public ExportOrderDto addBulks(@Parameter(description = "出口单ID") @RequestParam Long orderId,
                                       @RequestBody List<Long> bulkShipmentIds) {
        return exportOrderService.addBulks(orderId, bulkShipmentIds);
    }

    @Operation(summary = "从出口单移除走货计划")
    @PostMapping("exportOrder.removeBulk")
    public ExportOrderDto removeBulk(@Parameter(description = "出口单ID") @RequestParam Long orderId,
                                         @Parameter(description = "走货计划ID") @RequestParam Long bulkShipmentId) {
        return exportOrderService.removeBulk(orderId, bulkShipmentId);
    }

    @Operation(summary = "提交出口单（草稿→待受理）")
    @PostMapping("exportOrder.submit")
    public ExportOrderDto submit(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.submit(orderId);
    }

    @Operation(summary = "删除出口单（仅草稿可删）")
    @PostMapping("exportOrder.delete")
    public void delete(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        exportOrderService.delete(orderId);
    }

    @Operation(summary = "撤销出口单（待受理→草稿）")
    @PostMapping("exportOrder.revoke")
    public ExportOrderDto revoke(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.revoke(orderId);
    }

    @Operation(summary = "出口单下的大货列表（走货计划明细）")
    @GetMapping("exportOrder.listBulks")
    public List<BulkShipmentDto> listBulks(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listBulks(orderId);
    }

    @Operation(summary = "可添加的走货计划（与出口单同客户、草稿且未加入本出口单）")
    @GetMapping("exportOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listAvailableBulkShipments(orderId);
    }

    @Operation(summary = "添加采购物料到出口单（物料类型出口单）")
    @PostMapping("exportOrder.addMaterials")
    public ExportOrderDto addMaterials(@Parameter(description = "出口单ID") @RequestParam Long orderId,
                                          @RequestBody List<Long> purchaseScheduleIds) {
        return exportOrderService.addMaterials(orderId, purchaseScheduleIds);
    }

    @Operation(summary = "从出口单移除物料出运")
    @PostMapping("exportOrder.removeMaterial")
    public ExportOrderDto removeMaterial(@Parameter(description = "出口单ID") @RequestParam Long orderId,
                                            @Parameter(description = "物料出运ID") @RequestParam Long materialShipmentId) {
        return exportOrderService.removeMaterial(orderId, materialShipmentId);
    }

    @Operation(summary = "出口单下的物料出运列表")
    @GetMapping("exportOrder.listMaterials")
    public List<MaterialShipmentDto> listMaterials(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listMaterials(orderId);
    }

    @Operation(summary = "出口单下的物料申报要素列表")
    @GetMapping("exportOrder.listCustomsMaterials")
    public List<MaterialDto> listCustomsMaterials(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listCustomsMaterials(orderId);
    }

    @Operation(summary = "可添加的收料条目（已生效、未完成出运）")
    @GetMapping("exportOrder.listAvailableReceiptItems")
    public List<MaterialBatchDto> listAvailableReceiptItems(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listAvailableReceiptItems(orderId);
    }

    @Operation(summary = "重新计算物料价格（成本单价、报关单价、清关单价、税率、税金）")
    @PostMapping("exportOrder.recalculatePrices")
    public ExportOrderDto recalculatePrices(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.recalculatePrices(orderId);
    }

    @Operation(summary = "更新物料申报要素")
    @PostMapping("exportOrder.updateMaterialCustomsInfo")
    public void updateMaterialCustomsInfo(@Parameter(description = "出口单ID") @RequestParam Long orderId,
                                          @Valid @RequestBody List<UpdateMaterialCustomsCommand> commands) {
        exportOrderService.updateMaterialCustomsInfo(orderId, commands);
    }

    @Operation(summary = "获取大货出货列表")
    @GetMapping("exportOrder.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listBulkShipments(orderId);
    }

    @Operation(summary = "更新出货申报信息")
    @PostMapping("exportOrder.updateCustomsInfo")
    public void updateCustomsInfo(@Valid @RequestBody UpdateCustomsInfoCommand command) {
        exportOrderService.updateCustomsInfo(command);
    }

    @Operation(summary = "完成报关")
    @PostMapping("exportOrder.completeCustoms")
    public ExportOrderDto completeCustoms(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.complete(orderId);
    }

    @Operation(summary = "更新物料出运信息")
    @PostMapping("exportOrder.updateMaterialShipments")
    public void updateMaterialShipments(@Parameter(description = "出口单ID") @RequestParam Long orderId, @RequestBody List<UpdateMaterialShipmentCommand> commands) {
        exportOrderService.updateMaterialShipments(orderId, commands);
    }

    @Operation(summary = "预览报关单据")
    @GetMapping("exportOrder.previewDocuments")
    public List<?> previewDocuments(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.previewDocuments(orderId);
    }

    @Operation(summary = "生成报关单据")
    @PostMapping("exportOrder.generateDocuments")
    public List<?> generateDocuments(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.generateDocuments(orderId);
    }

    @Operation(summary = "获取已生成的报关单据列表")
    @GetMapping("exportOrder.listDocuments")
    public List<?> listDocuments(@Parameter(description = "出口单ID") @RequestParam Long orderId) {
        return exportOrderService.listDocuments(orderId);
    }

    @Operation(summary = "导出报关单据")
    @GetMapping("exportOrder.exportDocument")
    public Download exportDocument(@Parameter(description = "文件ID") @RequestParam Long fileId) {
        var result = exportOrderService.exportDocument(fileId);
        return Download.of(result.filename(), os -> os.write(result.bytes()));
    }

    @Operation(summary = "费用分摊")
    @PostMapping("exportOrder.allocateFees")
    public void allocateFees(@Parameter(description = "出口单ID") @RequestParam Long id) {
        exportOrderService.allocateFees(id);
    }
}
