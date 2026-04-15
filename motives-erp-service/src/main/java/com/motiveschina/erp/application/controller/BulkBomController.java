package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.vo.SysFileVo;
import com.motiveschina.erp.application.model.query.BulkBomQuery;
import com.motiveschina.erp.application.service.BulkBomService;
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
@Tag(name = "大货物料清单管理", description = "大货物料清单的管理接口")
@RequiredArgsConstructor
public class BulkBomController {

    private final BulkBomService bulkBomService;

    @Operation(summary = "保存")
    @PostMapping("bulkBom.save")
    public BulkBomDto save(@Valid @RequestBody BulkBomDto dto) {
        return bulkBomService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkBom.getById")
    public Optional<BulkBomDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkBomService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("bulkBom.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkBomService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkBom.query")
    public PageResult<BulkBomDto> query(@ParameterObject BulkBomQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkBomService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "添加订单")
    @PostMapping("bulkBom.addOrders")
    public BulkBomDto addOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId,
                                @RequestBody List<Long> orderIds) {
        return bulkBomService.addOrders(planId, orderIds);
    }

    @Operation(summary = "移除订单")
    @PostMapping("bulkBom.removeOrders")
    public BulkBomDto removeOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId,
                                   @RequestBody List<Long> orderIds) {
        return bulkBomService.removeOrders(planId, orderIds);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("bulkBom.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listAvailableOrders(planId);
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("bulkBom.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listBoundOrders(planId);
    }

    @Operation(summary = "提交")
    @PostMapping("bulkBom.submit")
    public BulkBomDto submit(@Parameter(description = "物料清单 ID") @RequestParam Long planId) {
        return bulkBomService.submit(planId);
    }

    @Operation(summary = "列出物料需求")
    @GetMapping("bulkBom.listMaterialRequest")
    public List<MaterialRequestDto> listMaterialPlanV2(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listMaterialRequest(planId);
    }

    @Operation(summary = "列出生产物料需求")
    @GetMapping("bulkBom.listProductionMaterialRequest")
    public List<ProductionMaterialRequestDto> listProductionMaterialRequest(
        @Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listProductionMaterialRequest(planId);
    }

    @Operation(summary = "计算物料需求")
    @PostMapping("bulkBom.calculateMaterialRequest")
    public List<MaterialRequestDto> calculateMaterialRequest(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.calculateMaterialRequest(planId);
    }

    @Operation(summary = "创建BOM")
    @PostMapping("bulkBom.createBom")
    public BulkBomGroupDto createBom(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.createBomGroup(planId);
    }

    @Operation(summary = "保存BOM")
    @PostMapping("bulkBom.saveBom")
    public BulkBomGroupDto saveBom(@Valid @RequestBody BulkBomGroupDto dto) {
        return bulkBomService.saveBom(dto);
    }

    @Operation(summary = "删除BOM")
    @PostMapping("bulkBom.deleteBom")
    public void deleteBom(@Parameter(description = "BOM ID") @RequestParam Long bomId) {
        bulkBomService.deleteBom(bomId);
    }

    @Operation(summary = "列出 BOM 图片")
    @GetMapping("bulkBom.listImages")
    public List<SysFileVo> listImages(@Parameter(description = "物料清单ID") @RequestParam Long bomId) {
        return bulkBomService.listImages(bomId);
    }

    @Operation(summary = "添加 BOM 图片")
    @PostMapping("bulkBom.addImage")
    public SysFileVo addImage(@Parameter(description = "物料清单ID") @RequestParam Long bomId,
                             @Parameter(description = "文件ID") @RequestParam Long sysFileId) {
        return bulkBomService.addImage(bomId, sysFileId);
    }

    @Operation(summary = "删除 BOM 图片")
    @PostMapping("bulkBom.removeImage")
    public void removeImage(@Parameter(description = "物料清单ID") @RequestParam Long bomId,
                           @Parameter(description = "文件ID") @RequestParam Long sysFileId) {
        bulkBomService.removeImage(bomId, sysFileId);
    }

}
