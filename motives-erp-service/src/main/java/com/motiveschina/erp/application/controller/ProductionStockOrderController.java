package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionStockOrderConverter;
import com.motiveschina.erp.application.converter.ProductionScheduleConverter;
import com.motiveschina.erp.application.model.command.UpdateProductionStockOrderMaterialActualCommand;
import com.motiveschina.erp.application.model.dto.ProductionStockOrderDto;
import com.motiveschina.erp.application.model.query.ProductionStockOrderQuery;
import com.motiveschina.erp.application.service.ProductionStockOrderService;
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
@Tag(name = "生产核料单管理", description = "生产核料单的管理接口")
@RequiredArgsConstructor
public class ProductionStockOrderController {

    private final ProductionStockOrderService productionStockOrderService;
    private final ProductionStockOrderConverter productionStockOrderConverter;
    private final ProductionScheduleConverter productionScheduleConverter;

    @Operation(summary = "根据ID获取核料单详情")
    @GetMapping("productionStockOrder.getById")
    public Optional<ProductionStockOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionStockOrderConverter.toDto(id);
    }

    @Operation(summary = "分页查询核料单")
    @GetMapping("productionStockOrder.query")
    public PageResult<ProductionStockOrderDto> query(@ParameterObject ProductionStockOrderQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionStockOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(productionStockOrderConverter::toDto);
    }

    @Operation(summary = "批量更新物料实际库存（物料汇总录入，按inventoryId顺序分摊）")
    @PostMapping("productionStockOrder.batchUpdateMaterialActual")
    public ProductionStockOrderDto batchUpdateMaterialActual(@Parameter(description = "核料单ID") @RequestParam Long remainId,
                                                              @Valid @RequestBody List<UpdateProductionStockOrderMaterialActualCommand> commands) {
        var remain = productionStockOrderService.batchUpdateMaterialActual(remainId, commands);
        return productionStockOrderConverter.toDto(remain);
    }

    @Operation(summary = "提交核料单（变更库存并锁定排产）")
    @PostMapping("productionStockOrder.submit")
    public ProductionStockOrderDto submit(@Parameter(description = "核料单ID") @RequestParam Long remainId) {
        var remain = productionStockOrderService.submit(remainId);
        return productionStockOrderConverter.toDto(remain);
    }

    @Operation(summary = "撤销核料单（退回库存并解锁排产）")
    @PostMapping("productionStockOrder.revoke")
    public ProductionStockOrderDto revoke(@Parameter(description = "核料单ID") @RequestParam Long remainId) {
        var remain = productionStockOrderService.revoke(remainId);
        return productionStockOrderConverter.toDto(remain);
    }

    @Operation(summary = "删除核料单（仅待处理/已撤销可删）")
    @PostMapping("productionStockOrder.delete")
    public void delete(@Parameter(description = "核料单ID") @RequestParam Long id) {
        productionStockOrderService.delete(id);
    }
}
