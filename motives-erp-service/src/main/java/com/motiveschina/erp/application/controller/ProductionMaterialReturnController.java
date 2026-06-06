package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.AddShipmentsCommand;
import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.MaterialConsumptionDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.model.vo.BulkShipmentSimpleVo;
import com.motiveschina.erp.application.service.ProductionMaterialReturnService;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "生产核料单管理", description = "生产核料单的管理接口")
@RequiredArgsConstructor
public class ProductionMaterialReturnController {

    private final ProductionMaterialReturnService productionMaterialReturnService;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionMaterialReturn.getById")
    public Optional<ProductionMaterialReturnDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionMaterialReturnService.getById(id);
    }

    @Operation(summary = "获取核料消耗明细")
    @GetMapping("productionMaterialReturn.getLines")
    public List<MaterialConsumptionDto> getLines(@Parameter(description = "核料单ID") @RequestParam Long returnId) {
        return productionMaterialReturnService.getLines(returnId);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionMaterialReturn.query")
    public PageResult<ProductionMaterialReturnDto> query(@ParameterObject ProductionMaterialReturnQuery query,
                                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionMaterialReturnService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "创建核料单")
    @PostMapping("productionMaterialReturn.create")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto create(@Valid @RequestBody CreateProductionMaterialReturnCommand command) {
        return productionMaterialReturnService.create(command);
    }

    @Operation(summary = "删除核料单")
    @PostMapping("productionMaterialReturn.delete")
    @Transactional(rollbackFor = Exception.class)
    public void delete(@Parameter(description = "核料单ID") @RequestParam Long id) {
        productionMaterialReturnService.delete(id);
    }

    @Operation(summary = "核料单添加走货")
    @PostMapping("productionMaterialReturn.addShipments")
    @Transactional(rollbackFor = Exception.class)
    public void addShipments(@Valid @RequestBody AddShipmentsCommand command) {
        productionMaterialReturnService.addShipments(command);
    }

    @Operation(summary = "核料单移除走货")
    @PostMapping("productionMaterialReturn.removeShipment")
    @Transactional(rollbackFor = Exception.class)
    public void removeShipment(@Parameter(description = "核料单ID") @RequestParam Long returnId,
                                @Parameter(description = "走货ID") @RequestParam Long shipmentId) {
        productionMaterialReturnService.removeShipment(returnId, shipmentId);
    }

    @Operation(summary = "生成核料消耗明细")
    @PostMapping("productionMaterialReturn.generateLines")
    @Transactional(rollbackFor = Exception.class)
    public List<MaterialConsumptionDto> generateLines(@Parameter(description = "核料单ID") @RequestParam Long returnId) {
        return productionMaterialReturnService.generateLines(returnId);
    }

    @Operation(summary = "更新核料消耗明细（实际余量、备注）")
    @PostMapping("productionMaterialReturn.updateItems")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(@Parameter(description = "核料单ID") @RequestParam Long id,
                                                    @Valid @RequestBody List<MaterialConsumptionDto> lineDtos) {
        return productionMaterialReturnService.updateItems(id, lineDtos);
    }

    @Operation(summary = "提交核料单")
    @PostMapping("productionMaterialReturn.submit")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto submit(@Parameter(description = "核料单ID") @RequestParam Long id) {
        return productionMaterialReturnService.submit(id);
    }

    @Operation(summary = "撤销核料单")
    @PostMapping("productionMaterialReturn.revoke")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto revoke(@Parameter(description = "核料单ID") @RequestParam Long id) {
        return productionMaterialReturnService.revoke(id);
    }

    @Operation(summary = "获取可添加的走货列表（按工厂）")
    @GetMapping("productionMaterialReturn.listAvailableShipments")
    public List<BulkShipmentSimpleVo> listAvailableShipmentsForMaterialReturn(@Parameter(description = "工厂ID") @RequestParam Long factoryId) {
        return productionMaterialReturnService.listAvailableShipments(factoryId);
    }

    @Operation(summary = "获取核料单已关联的走货列表")
    @GetMapping("productionMaterialReturn.getLinkedShipments")
    public List<BulkShipmentSimpleVo> getLinkedShipments(@Parameter(description = "核料单ID") @RequestParam Long returnId) {
        return productionMaterialReturnService.getLinkedShipments(returnId);
    }
}
