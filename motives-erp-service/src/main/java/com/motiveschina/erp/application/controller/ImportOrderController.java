package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddMaterialImportCommand;
import com.motiveschina.erp.application.model.command.BatchSaveBondedsCommand;
import com.motiveschina.erp.application.model.dto.ImportEntryDto;
import com.motiveschina.erp.application.model.dto.ImportOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialBondedDto;
import com.motiveschina.erp.application.model.dto.MaterialImportDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.query.ImportOrderQuery;
import com.motiveschina.erp.application.service.ImportOrderService;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@Tag(name = "进口单", description = "进口单查询、创建、保存、提交、完成、撤销接口")
@RequiredArgsConstructor
public class ImportOrderController {

    private final ImportOrderService importOrderService;

    @Operation(summary = "根据ID获取进口单")
    @GetMapping("importOrder.getById")
    public ImportOrderDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return importOrderService.getById(id);
    }

    @Operation(summary = "分页查询进口单")
    @GetMapping("importOrder.query")
    public PageResult<ImportOrderDto> query(@ParameterObject ImportOrderQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = importOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "创建进口单")
    @PostMapping("importOrder.create")
    public ImportOrderDto create(@RequestBody ImportOrderDto dto) {
        return importOrderService.create(dto);
    }

    @Operation(summary = "编辑进口单（仅草稿可修改）")
    @PostMapping("importOrder.update")
    public ImportOrderDto update(@Parameter(description = "进口单ID") @RequestParam Long id,
                                 @RequestBody ImportOrderDto dto) {
        return importOrderService.update(id, dto);
    }

    @Operation(summary = "提交进口单（仅草稿可提交）")
    @PostMapping("importOrder.submit")
    public ImportOrderDto submit(@Parameter(description = "进口单ID") @RequestParam Long id) {
        return importOrderService.submit(id);
    }

    @Operation(summary = "完成进口单（仅已提交可完成）")
    @PostMapping("importOrder.complete")
    public ImportOrderDto complete(@Parameter(description = "进口单ID") @RequestParam Long id) {
        return importOrderService.complete(id);
    }

    @Operation(summary = "撤销进口单（已提交→草稿，已完成→已提交）")
    @PostMapping("importOrder.revoke")
    public ImportOrderDto revoke(@Parameter(description = "进口单ID") @RequestParam Long id) {
        return importOrderService.revoke(id);
    }

    @Operation(summary = "删除进口单（仅草稿可删除）")
    @PostMapping("importOrder.delete")
    public void delete(@Parameter(description = "进口单ID") @RequestParam Long id) {
        importOrderService.delete(id);
    }

    @Operation(summary = "新增物料进口明细（仅草稿可添加）")
    @PostMapping("importOrder.addMaterialImport")
    public MaterialImportDto addMaterialImport(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                               @RequestBody MaterialImportDto dto) {
        return importOrderService.addMaterialImport(importOrderId, dto);
    }

    @Operation(summary = "编辑物料进口明细（仅草稿可编辑）")
    @PostMapping("importOrder.updateMaterialImport")
    public MaterialImportDto updateMaterialImport(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                                  @Parameter(description = "物料进口ID") @RequestParam Long materialImportId,
                                                  @RequestBody MaterialImportDto dto) {
        return importOrderService.updateMaterialImport(importOrderId, materialImportId, dto);
    }

    @Operation(summary = "删除物料进口明细（仅草稿可删除）")
    @PostMapping("importOrder.deleteMaterialImport")
    public void deleteMaterialImport(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                     @Parameter(description = "物料进口ID") @RequestParam Long materialImportId) {
        importOrderService.deleteMaterialImport(importOrderId, materialImportId);
    }

    @Operation(summary = "新增保税物料（仅已提交可添加）")
    @PostMapping("importOrder.addMaterialBonded")
    public MaterialBondedDto addMaterialBonded(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                               @Parameter(description = "物料进口ID") @RequestParam Long materialImportId,
                                               @RequestBody MaterialBondedDto dto) {
        return importOrderService.addMaterialBonded(importOrderId, materialImportId, dto);
    }

    @Operation(summary = "编辑保税物料（仅已提交可编辑）")
    @PostMapping("importOrder.updateMaterialBonded")
    public MaterialBondedDto updateMaterialBonded(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                                  @Parameter(description = "物料进口ID") @RequestParam Long materialImportId,
                                                  @Parameter(description = "保税物料ID") @RequestParam Long bondedId,
                                                  @RequestBody MaterialBondedDto dto) {
        return importOrderService.updateMaterialBonded(importOrderId, materialImportId, bondedId, dto);
    }

    @Operation(summary = "删除保税物料（仅已提交可删除）")
    @PostMapping("importOrder.deleteMaterialBonded")
    public void deleteMaterialBonded(@Parameter(description = "进口单ID") @RequestParam Long importOrderId,
                                     @Parameter(description = "物料进口ID") @RequestParam Long materialImportId,
                                     @Parameter(description = "保税物料ID") @RequestParam Long bondedId) {
        importOrderService.deleteMaterialBonded(importOrderId, materialImportId, bondedId);
    }

    @Operation(summary = "批量保存保税物料分配")
    @PostMapping("importOrder.batchSaveBondeds")
    public ImportOrderDto batchSaveBondeds(@RequestBody BatchSaveBondedsCommand command) {
        return importOrderService.batchSaveBondeds(command);
    }

    @Operation(summary = "批量新增物料进口明细")
    @PostMapping("importOrder.addMaterialImports")
    public ImportOrderDto addMaterialImports(
        @Parameter(description = "进口单ID") @RequestParam Long importOrderId,
        @RequestBody AddMaterialImportCommand command) {
        return importOrderService.addMaterialImports(importOrderId, command);
    }

    @Operation(summary = "获取物料进口明细列表")
    @GetMapping("importOrder.listMaterialImports")
    public List<MaterialImportDto> listMaterialImports(@Parameter(description = "进口单ID") @RequestParam Long importOrderId) {
        return importOrderService.listMaterialImports(importOrderId);
    }

    @Operation(summary = "调整进口申报条目的申报总价（仅已提交可操作）")
    @PostMapping("importOrder.updateImportEntryAmount")
    public ImportEntryDto updateImportEntryAmount(
        @Parameter(description = "进口单ID") @RequestParam Long importOrderId,
        @Parameter(description = "申报条目ID") @RequestParam Long importEntryId,
        @Parameter(description = "申报总价") @RequestParam BigDecimal declaredTotalAmount) {
        return importOrderService.updateImportEntryAmount(importOrderId, importEntryId, declaredTotalAmount);
    }

    @Operation(summary = "从进口单生成物料收料单")
    @PostMapping("importOrder.generateReceipts")
    public List<MaterialReceiptDto> generateReceipts(@Parameter(description = "进口单ID") @RequestParam Long id) {
        return importOrderService.generateReceiptsFromImport(id);
    }
}