package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.BulkBomConverter;
import com.motiveschina.erp.application.converter.BulkBomGroupConverter;
import com.motiveschina.erp.application.converter.BulkOrderConverter;
import com.motiveschina.erp.application.converter.MaterialRequestConverter;
import com.motiveschina.erp.application.model.dto.BulkBomDto;
import com.motiveschina.erp.application.model.dto.BulkBomGroupDto;
import com.motiveschina.erp.application.model.dto.BulkOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.query.BulkBomQuery;
import com.motiveschina.erp.application.service.BulkBomService;
import com.motiveschina.erp.domain.bulk.bom.BulkBomRepository;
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
    private final BulkOrderConverter bulkOrderConverter;
    private final BulkBomConverter bulkBomConverter;
    private final MaterialRequestConverter materialRequestConverter;
    private final BulkBomGroupConverter bulkBomGroupConverter;
    private final BulkBomRepository bulkBomRepository;

    @Operation(summary = "保存")
    @PostMapping("bulkBom.save")
    public BulkBomDto save(@Valid @RequestBody BulkBomDto dto) {
        var plan = bulkBomService.save(dto);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkBom.getById")
    public Optional<BulkBomDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkBomRepository.findById(id).map(bulkBomConverter::toDto);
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
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(bulkBomConverter::toDto);
    }

    @Operation(summary = "添加订单")
    @PostMapping("bulkBom.addOrders")
    public BulkBomDto addOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId,
                                @RequestBody List<Long> orderIds) {
        var plan = bulkBomService.addOrders(planId, orderIds);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "移除订单")
    @PostMapping("bulkBom.removeOrders")
    public BulkBomDto removeOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId,
                                   @RequestBody List<Long> orderIds) {
        var plan = bulkBomService.removeOrders(planId, orderIds);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "列出可用订单")
    @GetMapping("bulkBom.listAvailableOrders")
    public List<BulkOrderDto> listAvailableOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listAvailableOrders(planId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "列出已绑定订单")
    @GetMapping("bulkBom.listBoundOrders")
    public List<BulkOrderDto> listBoundOrders(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listBoundOrders(planId)
            .stream()
            .map(bulkOrderConverter::toDto)
            .toList();
    }

    @Operation(summary = "提交")
    @PostMapping("bulkBom.submit")
    public BulkBomDto submit(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        var plan = bulkBomService.submit(planId);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "关闭")
    @PostMapping("bulkBom.close")
    public BulkBomDto close(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        var plan = bulkBomService.close(planId);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "重新开启")
    @PostMapping("bulkBom.reopen")
    public BulkBomDto reopen(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        var plan = bulkBomService.reopen(planId);
        return bulkBomConverter.toDto(plan);
    }

    @Operation(summary = "列出物料需求V2")
    @GetMapping("bulkBom.listMaterialRequest")
    public List<MaterialRequestDto> listMaterialPlanV2(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        return bulkBomService.listMaterialRequest(planId)
            .stream()
            .map(materialRequestConverter::toDto)
            .toList();
    }

    @Operation(summary = "创建BOM")
    @PostMapping("bulkBom.createBom")
    public BulkBomGroupDto createBom(@Parameter(description = "物料清单ID") @RequestParam Long planId) {
        var bom = bulkBomService.createBom(planId);
        return bulkBomGroupConverter.toDto(bom);
    }

    @Operation(summary = "保存BOM")
    @PostMapping("bulkBom.saveBom")
    public BulkBomGroupDto saveBom(@Valid @RequestBody BulkBomGroupDto dto) {
        var bom = bulkBomService.saveBom(dto);
        return bulkBomGroupConverter.toDto(bom);
    }

    @Operation(summary = "删除BOM")
    @PostMapping("bulkBom.deleteBom")
    public void deleteBom(@Parameter(description = "BOM ID") @RequestParam Long bomId) {
        bulkBomService.deleteBom(bomId);
    }

}
