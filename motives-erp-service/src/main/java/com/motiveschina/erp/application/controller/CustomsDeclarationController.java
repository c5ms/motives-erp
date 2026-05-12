package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.DeclarationElementUpdateCommand;
import com.motiveschina.erp.application.model.command.UpdateCustomsInfoCommand;
import com.motiveschina.erp.application.model.dto.CustomsDeclarationDto;
import com.motiveschina.erp.application.model.dto.CustomsDeclarationFileDto;
import com.motiveschina.erp.application.model.dto.CusDeclareGoodDto;
import com.motiveschina.erp.application.model.dto.DeliveryRequestDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.MaterialShipmentDto;
import com.motiveschina.erp.application.model.query.CustomsDeclarationQuery;
import com.motiveschina.erp.application.service.CustomsDeclarationService;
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
@Tag(name = "报关受理", description = "报关受理管理接口")
@RequiredArgsConstructor
public class CustomsDeclarationController {

    private final CustomsDeclarationService customsDeclarationService;

    @Operation(summary = "创建报关受理")
    @PostMapping("customsDeclaration.create")
    public CustomsDeclarationDto create(@Valid @RequestBody CustomsDeclarationDto dto) {
        return customsDeclarationService.create(dto);
    }

    @Operation(summary = "保存报关受理基本信息")
    @PostMapping("customsDeclaration.save")
    public CustomsDeclarationDto save(@Valid @RequestBody CustomsDeclarationDto dto) {
        return customsDeclarationService.save(dto);
    }

    @Operation(summary = "根据ID获取报关受理")
    @GetMapping("customsDeclaration.getById")
    public CustomsDeclarationDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return customsDeclarationService.getById(id);
    }

    @Operation(summary = "分页查询报关受理")
    @GetMapping("customsDeclaration.query")
    public PageResult<CustomsDeclarationDto> query(@ParameterObject CustomsDeclarationQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = customsDeclarationService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "提交报关受理")
    @PostMapping("customsDeclaration.submit")
    public CustomsDeclarationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return customsDeclarationService.submit(id);
    }

    @Operation(summary = "删除报关受理")
    @PostMapping("customsDeclaration.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        customsDeclarationService.delete(id);
    }

    @Operation(summary = "添加出运委托")
    @PostMapping("customsDeclaration.addDeliveryRequests")
    public CustomsDeclarationDto addDeliveryRequests(@Parameter(description = "报关受理ID") @RequestParam Long declarationId,
                                                      @RequestBody List<Long> deliveryRequestIds) {
        return customsDeclarationService.addDeliveryRequests(declarationId, deliveryRequestIds);
    }

    @Operation(summary = "移除出运委托")
    @PostMapping("customsDeclaration.removeDeliveryRequest")
    public CustomsDeclarationDto removeDeliveryRequest(@Parameter(description = "报关受理ID") @RequestParam Long declarationId,
                                                        @Parameter(description = "出运委托ID") @RequestParam Long requestId) {
        return customsDeclarationService.removeDeliveryRequest(declarationId, requestId);
    }

    @Operation(summary = "已关联的出运委托列表")
    @GetMapping("customsDeclaration.listBoundDeliveryRequests")
    public List<DeliveryRequestDto> listBoundDeliveryRequests(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.listBoundDeliveryRequests(declarationId);
    }

    @Operation(summary = "可添加的出运委托列表")
    @GetMapping("customsDeclaration.listAvailableDeliveryRequests")
    public List<DeliveryRequestDto> listAvailableDeliveryRequests(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.listAvailableDeliveryRequests(declarationId);
    }

    @Operation(summary = "大货出运明细列表")
    @GetMapping("customsDeclaration.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.listBulkShipments(declarationId);
    }

    @Operation(summary = "物料出运明细列表")
    @GetMapping("customsDeclaration.listMaterialShipments")
    public List<MaterialShipmentDto> listMaterialShipments(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.listMaterialShipments(declarationId);
    }

    @Operation(summary = "生成报关单据")
    @PostMapping("customsDeclaration.generateDocuments")
    public List<CustomsDeclarationFileDto> generateDocuments(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.generateDocuments(declarationId);
    }

    @Operation(summary = "获取报关单据列表")
    @GetMapping("customsDeclaration.listDocuments")
    public List<CustomsDeclarationFileDto> listDocuments(@Parameter(description = "报关受理ID") @RequestParam Long declarationId) {
        return customsDeclarationService.listDocuments(declarationId);
    }

    @Operation(summary = "导出报关单据")
    @GetMapping(value = "customsDeclaration.exportDocument", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Download exportDocument(@Parameter(description = "单据ID") @RequestParam Long fileId) throws IOException {
        var result = customsDeclarationService.exportDocument(fileId);
        return Download.of(result.filename(), new ByteArrayInputStream(result.bytes()))
            .setContentLength((long) result.bytes().length);
    }

    @Operation(summary = "获取报关商品列表")
    @GetMapping("customsDeclaration.listDeclarationGoods")
    public List<CusDeclareGoodDto> listDeclarationGoods(@Parameter(description = "单据ID") @RequestParam Long fileId) {
        return customsDeclarationService.listDeclarationGoods(fileId);
    }

    @Operation(summary = "更新申报要素")
    @PostMapping("customsDeclaration.updateDeclarationElements")
    public void updateDeclarationElements(@Valid @RequestBody List<DeclarationElementUpdateCommand> commands) {
        customsDeclarationService.updateDeclarationElements(commands);
    }

    @Operation(summary = "更新报关信息")
    @PostMapping("customsDeclaration.updateCustomsInfo")
    public void updateCustomsInfo(@Valid @RequestBody UpdateCustomsInfoCommand command) {
        customsDeclarationService.updateCustomsInfo(command);
    }
}