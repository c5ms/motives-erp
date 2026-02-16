package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionMaterialReturnConverter;
import com.motiveschina.erp.application.model.command.CreateProductionMaterialReturnCommand;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReturnItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReturnQuery;
import com.motiveschina.erp.application.service.ProductionMaterialReturnService;
import com.motiveschina.erp.domain.production.material.ProductionMaterialReturnRepository;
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
@Tag(name = "生产和料单管理", description = "生产和料单的管理接口")
@RequiredArgsConstructor
public class ProductionMaterialReturnController {

    private final ProductionMaterialReturnService productionMaterialReturnService;
    private final ProductionMaterialReturnConverter productionMaterialReturnConverter;
    private final ProductionMaterialReturnRepository productionMaterialReturnRepository;

    @Operation(summary = "根据ID获取")
    @GetMapping("productionMaterialReturn.getById")
    public Optional<ProductionMaterialReturnDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionMaterialReturnRepository.findById(id).map(productionMaterialReturnConverter::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionMaterialReturn.query")
    public PageResult<ProductionMaterialReturnDto> query(@ParameterObject ProductionMaterialReturnQuery query,
                                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionMaterialReturnService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionMaterialReturnConverter::toDto);
    }

    @Operation(summary = "创建和料单")
    @PostMapping("productionMaterialReturn.create")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto create(@Valid @RequestBody CreateProductionMaterialReturnCommand command) {
        var returnDoc = productionMaterialReturnService.create(command);
        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Operation(summary = "删除和料单")
    @PostMapping("productionMaterialReturn.delete")
    @Transactional(rollbackFor = Exception.class)
    public void delete(@Parameter(description = "和料单ID") @RequestParam Long id) {
        productionMaterialReturnService.delete(id);
    }

    @Operation(summary = "更新和料单明细（实际余量、备注）")
    @PostMapping("productionMaterialReturn.updateItems")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto updateItems(@Parameter(description = "和料单ID") @RequestParam Long id,
                                                   @Valid @RequestBody List<ProductionMaterialReturnItemDto> itemDtos) {
        var returnDoc = productionMaterialReturnService.updateItems(id, itemDtos);
        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Operation(summary = "提交和料单（按实际余量计算消耗并扣减库存）")
    @PostMapping("productionMaterialReturn.submit")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto submit(@Parameter(description = "和料单ID") @RequestParam Long id) {
        var returnDoc = productionMaterialReturnService.submit(id);
        return productionMaterialReturnConverter.toDto(returnDoc);
    }

    @Operation(summary = "撤销和料单")
    @PostMapping("productionMaterialReturn.revoke")
    @Transactional(rollbackFor = Exception.class)
    public ProductionMaterialReturnDto revoke(@Parameter(description = "和料单ID") @RequestParam Long id) {
        var returnDoc = productionMaterialReturnService.revoke(id);
        return productionMaterialReturnConverter.toDto(returnDoc);
    }
}
