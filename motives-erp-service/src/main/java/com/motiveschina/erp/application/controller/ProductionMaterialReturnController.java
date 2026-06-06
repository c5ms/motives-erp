package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.MaterialRequestDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionScheduleDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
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

    @Operation(summary = "获取核料明细")
    @GetMapping("productionMaterialReturn.getRequests")
    public List<MaterialRequestDto> getRequests(@Parameter(description = "核料单ID") @RequestParam Long returnId) {
        return productionMaterialReturnService.getRequests(returnId);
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

    @Operation(summary = "更新核料单明细（实际余量、备注）")
    @PostMapping("productionMaterialReturn.updateItems")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(@Parameter(description = "核料单ID") @RequestParam Long id,
                                                   @Valid @RequestBody List<MaterialRequestDto> itemDtos) {
        return productionMaterialReturnService.updateItems(id, itemDtos);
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

    @Operation(summary = "获取可核料的排产列表")
    @GetMapping("productionMaterialReturn.listAvailableSchedules")
    public List<ProductionScheduleDto> listAvailableSchedulesForMaterialReturn() {
        return productionMaterialReturnService.listAvailableSchedulesForMaterialReturn();
    }
}
