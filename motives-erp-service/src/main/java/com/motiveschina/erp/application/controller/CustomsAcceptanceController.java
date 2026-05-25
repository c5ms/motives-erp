package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.command.UpdateMaterialCustomsCommand;
import com.motiveschina.erp.application.model.dto.CustomsAcceptanceDto;
import com.motiveschina.erp.application.model.dto.CustomsAcceptanceFileDto;
import com.motiveschina.erp.application.model.dto.CustomsAcceptancePreviewDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.MaterialDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.CustomsAcceptanceQuery;
import com.motiveschina.erp.application.service.CustomsAcceptanceService;
import com.motiveschina.erp.domain.core.model.GoodType;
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

@RestController
@Tag(name = "关务受理", description = "关务受理管理接口")
@RequiredArgsConstructor
public class CustomsAcceptanceController {

    private final CustomsAcceptanceService customsAcceptanceService;

    @Operation(summary = "创建关务受理")
    @PostMapping("customsAcceptance.create")
    public CustomsAcceptanceDto create(@Valid @RequestBody CustomsAcceptanceDto dto) {
        return customsAcceptanceService.create(dto);
    }

    @Operation(summary = "保存关务受理基本信息")
    @PostMapping("customsAcceptance.save")
    public CustomsAcceptanceDto save(@Valid @RequestBody CustomsAcceptanceDto dto) {
        return customsAcceptanceService.save(dto);
    }

    @Operation(summary = "根据ID获取关务受理")
    @GetMapping("customsAcceptance.getById")
    public CustomsAcceptanceDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return customsAcceptanceService.getById(id);
    }

    @Operation(summary = "分页查询关务受理")
    @GetMapping("customsAcceptance.query")
    public PageResult<CustomsAcceptanceDto> query(@ParameterObject CustomsAcceptanceQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = customsAcceptanceService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "提交关务受理")
    @PostMapping("customsAcceptance.submit")
    public CustomsAcceptanceDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return customsAcceptanceService.submit(id);
    }

    @Operation(summary = "撤销关务受理")
    @PostMapping("customsAcceptance.revoke")
    public CustomsAcceptanceDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return customsAcceptanceService.revoke(id);
    }

    @Operation(summary = "删除关务受理")
    @PostMapping("customsAcceptance.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        customsAcceptanceService.delete(id);
    }

    @Operation(summary = "添加出运委托")
    @PostMapping("customsAcceptance.addShipmentOrders")
    public CustomsAcceptanceDto addShipmentOrders(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId,
                                                      @RequestBody List<Long> shipmentOrderIds) {
        return customsAcceptanceService.addShipmentOrders(acceptanceId, shipmentOrderIds);
    }

    @Operation(summary = "移除出运委托")
    @PostMapping("customsAcceptance.removeShipmentOrder")
    public CustomsAcceptanceDto removeShipmentOrder(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId,
                                                        @Parameter(description = "出运委托ID") @RequestParam Long orderId) {
        return customsAcceptanceService.removeShipmentOrder(acceptanceId, orderId);
    }

    @Operation(summary = "已关联的出运委托列表")
    @GetMapping("customsAcceptance.listBoundShipmentOrders")
    public List<ShipmentOrderDto> listBoundShipmentOrders(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listBoundShipmentOrders(acceptanceId);
    }

    @Operation(summary = "可添加的出运委托列表")
    @GetMapping("customsAcceptance.listAvailableShipmentOrders")
    public List<ShipmentOrderDto> listAvailableShipmentOrders(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listAvailableShipmentOrders(acceptanceId);
    }

    @Operation(summary = "大货出运明细列表")
    @GetMapping("customsAcceptance.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listBulkShipments(acceptanceId);
    }

    @Operation(summary = "物料出运明细列表")
    @GetMapping("customsAcceptance.listMaterialShipments")
    public List<MaterialShipmentDto> listMaterialShipments(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listMaterialShipments(acceptanceId);
    }

    @Operation(summary = "预览报关单据")
    @GetMapping("customsAcceptance.previewDocuments")
    public List<CustomsAcceptancePreviewDto> previewDocuments(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.previewDocuments(acceptanceId);
    }

    @Operation(summary = "生成报关单据")
    @PostMapping("customsAcceptance.generateDocuments")
    public List<CustomsAcceptanceFileDto> generateDocuments(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.generateDocuments(acceptanceId);
    }

    @Operation(summary = "获取报关单据列表")
    @GetMapping("customsAcceptance.listDocuments")
    public List<CustomsAcceptanceFileDto> listDocuments(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listDocuments(acceptanceId);
    }

    @Operation(summary = "导出报关单据")
    @GetMapping(value = "customsAcceptance.exportDocument", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Download exportDocument(@Parameter(description = "单据ID") @RequestParam Long fileId) throws IOException {
        var result = customsAcceptanceService.exportDocument(fileId);
        return Download.of(result.filename(), new ByteArrayInputStream(result.bytes()))
            .setContentLength((long) result.bytes().length);
    }

    @Operation(summary = "更新报关信息")
    @PostMapping("customsAcceptance.updateCustomsInfo")
    public void updateCustomsInfo(@Valid @RequestBody UpdateCustomsInfoCommand command) {
        customsAcceptanceService.updateCustomsInfo(command);
    }

    @Operation(summary = "获取物料列表")
    @GetMapping("customsAcceptance.listMaterials")
    public List<MaterialDto> listMaterials(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId) {
        return customsAcceptanceService.listMaterials(acceptanceId);
    }

    @Operation(summary = "更新物料报关信息")
    @PostMapping("customsAcceptance.updateMaterialCustomsInfo")
    public void updateMaterialCustomsInfo(@Parameter(description = "关务受理ID") @RequestParam Long acceptanceId,
                                          @Valid @RequestBody List<UpdateMaterialCustomsCommand> commands) {
        customsAcceptanceService.updateMaterialCustomsInfo(acceptanceId, commands);
    }

}
