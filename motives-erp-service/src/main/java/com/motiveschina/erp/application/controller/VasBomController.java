package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialCalculateResultDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.dto.VasBomDto;
import com.motiveschina.erp.application.model.dto.VasBomSkuDto;
import com.motiveschina.erp.application.model.command.VasBomAddItemCommand;
import com.motiveschina.erp.application.model.command.VasBomClearSkuCommand;
import com.motiveschina.erp.application.model.command.VasBomRemoveItemCommand;
import com.motiveschina.erp.application.model.command.VasBomUpdateItemCommand;
import com.motiveschina.erp.application.model.query.VasBomQuery;
import com.motiveschina.erp.application.service.VasBomService;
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
@Tag(name = "VAS物料清单管理", description = "VAS物料清单的管理接口")
@RequiredArgsConstructor
public class VasBomController {

    private final VasBomService vasBomService;

    @Operation(summary = "创建VAS清单")
    @PostMapping("vasBom.create")
    public VasBomDto create(@RequestBody VasBomDto dto) {
        return vasBomService.create(dto);
    }

    @Operation(summary = "更新VAS清单")
    @PostMapping("vasBom.update")
    public VasBomDto update(@RequestBody VasBomDto dto) {
        return vasBomService.update(dto);
    }

    @Operation(summary = "删除VAS清单")
    @PostMapping("vasBom.delete")
    public void delete(@Parameter(description = "VAS清单ID") @RequestParam Long id) {
        vasBomService.delete(id);
    }

    @Operation(summary = "获取VAS清单详情")
    @GetMapping("vasBom.getById")
    public Optional<VasBomDto> getById(@Parameter(description = "VAS清单ID") @RequestParam Long id) {
        return vasBomService.getById(id);
    }

    @Operation(summary = "分页查询VAS清单")
    @GetMapping("vasBom.query")
    public PageResult<VasBomDto> query(
        @ParameterObject VasBomQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var result = vasBomService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "提交生效VAS清单")
    @PostMapping("vasBom.submit")
    public VasBomDto submit(@Parameter(description = "VAS清单ID") @RequestParam Long id) {
        return vasBomService.submit(id);
    }

    @Operation(summary = "获取SKU列表（含已配置物料）")
    @GetMapping("vasBom.listSkus")
    public List<VasBomSkuDto> listSkus(@Parameter(description = "VAS清单ID") @RequestParam Long vasBomId) {
        return vasBomService.listSkus(vasBomId);
    }

    @Operation(summary = "为SKU添加物料")
    @PostMapping("vasBom.addItem")
    public VasBomDto addItem(@RequestBody VasBomAddItemCommand command) {
        return vasBomService.addItem(command);
    }

    @Operation(summary = "更新物料配置行")
    @PostMapping("vasBom.updateItem")
    public VasBomDto updateItem(@RequestBody VasBomUpdateItemCommand command) {
        return vasBomService.updateItem(command);
    }

    @Operation(summary = "删除物料配置行")
    @PostMapping("vasBom.removeItem")
    public VasBomDto removeItem(@RequestBody VasBomRemoveItemCommand command) {
        return vasBomService.removeItem(command);
    }

    @Operation(summary = "清空某个SKU的所有物料配置")
    @PostMapping("vasBom.clearSku")
    public VasBomDto clearSku(@RequestBody VasBomClearSkuCommand command) {
        return vasBomService.clearSku(command);
    }

    @Operation(summary = "确认物料配置行")
    @PostMapping("vasBom.confirmItem")
    public VasBomDto confirmItem(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId,
        @Parameter(description = "物料行ID") @RequestParam Long itemId
    ) {
        return vasBomService.confirmItem(vasBomId, itemId);
    }

    @Operation(summary = "撤销物料配置行")
    @PostMapping("vasBom.revokeItem")
    public VasBomDto revokeItem(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId,
        @Parameter(description = "物料行ID") @RequestParam Long itemId
    ) {
        return vasBomService.revokeItem(vasBomId, itemId);
    }

    @Operation(summary = "计算物料需求")
    @PostMapping("vasBom.calculateMaterialRequest")
    public MaterialCalculateResultDto calculateMaterialRequest(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId
    ) {
        return vasBomService.calculateMaterialRequest(vasBomId);
    }

    @Operation(summary = "查询物料需求列表")
    @GetMapping("vasBom.listMaterialRequests")
    public List<MaterialRequestDto> listMaterialRequests(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId
    ) {
        return vasBomService.listMaterialRequests(vasBomId);
    }

    @Operation(summary = "添加订单到VAS清单")
    @PostMapping("vasBom.addOrders")
    public VasBomDto addOrders(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId,
        @RequestBody List<Long> orderIds
    ) {
        return vasBomService.addOrders(vasBomId, orderIds);
    }

    @Operation(summary = "从VAS清单移除订单")
    @PostMapping("vasBom.removeOrders")
    public VasBomDto removeOrders(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId,
        @RequestBody List<Long> orderIds
    ) {
        return vasBomService.removeOrders(vasBomId, orderIds);
    }

    @Operation(summary = "查询已绑定订单")
    @GetMapping("vasBom.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId
    ) {
        return vasBomService.listBoundOrders(vasBomId);
    }

    @Operation(summary = "查询可绑定订单")
    @GetMapping("vasBom.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId
    ) {
        return vasBomService.listAvailableOrders(vasBomId);
    }

    @Operation(summary = "查询VAS生产物料需求")
    @GetMapping("vasBom.listProductionMaterialRequests")
    public List<ProductionMaterialRequestDto> listProductionMaterialRequests(
        @Parameter(description = "VAS清单ID") @RequestParam Long vasBomId
    ) {
        return vasBomService.listProductionMaterialRequests(vasBomId);
    }
}