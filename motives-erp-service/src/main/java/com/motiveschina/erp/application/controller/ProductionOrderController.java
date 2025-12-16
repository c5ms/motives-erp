package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionOrderConverter;
import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.query.ProductionOrderQuery;
import com.motiveschina.erp.application.service.ProductionOrderService;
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

import java.util.Optional;

@RestController
@Tag(name = "加工单管理", description = "加工单的管理接口")
@RequiredArgsConstructor
public class ProductionOrderController {

    private final ProductionOrderService productionOrderService;
    private final ProductionOrderConverter productionOrderConverter;

    @Operation(summary = "保存")
    @PostMapping("productionOrder.save")
    public ProductionOrderDto save(@Valid @RequestBody ProductionOrderDto dto) {
        var order = productionOrderService.save(dto);
        return productionOrderConverter.toDto(order);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionOrder.getById")
    public Optional<ProductionOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionOrderConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionOrder.query")
    public PageResult<ProductionOrderDto> query(@ParameterObject ProductionOrderQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionOrderConverter::toDto);
    }

    @Operation(summary = "提交")
    @PostMapping("productionOrder.submit")
    public ProductionOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var order = productionOrderService.submit(id);
        return productionOrderConverter.toDto(order);
    }

    @Operation(summary = "删除")
    @PostMapping("productionOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        productionOrderService.delete(id);
    }

}
