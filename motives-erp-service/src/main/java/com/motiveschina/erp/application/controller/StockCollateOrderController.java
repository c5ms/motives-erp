package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.StockCollateOrderDto;
import com.motiveschina.erp.application.model.dto.StockCollateOrderSaveItemDto;
import com.motiveschina.erp.application.model.query.StockCollateOrderQuery;
import com.motiveschina.erp.application.service.StockCollateOrderService;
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
@Tag(name = "库存盘点单管理", description = "库存盘点单的管理接口")
@RequiredArgsConstructor
public class StockCollateOrderController {

    private final StockCollateOrderService stockCollateOrderService;

    @Operation(summary = "分页查询")
    @GetMapping("stockCollateOrder.query")
    public PageResult<StockCollateOrderDto> query(@ParameterObject StockCollateOrderQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockCollateOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("stockCollateOrder.getById")
    public Optional<StockCollateOrderDto> getById(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        return stockCollateOrderService.getById(id);
    }

    @Operation(summary = "保存")
    @PostMapping("stockCollateOrder.save")
    public StockCollateOrderDto save(@Valid @RequestBody StockCollateOrderDto dto) {
        return stockCollateOrderService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("stockCollateOrder.delete")
    public void delete(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        stockCollateOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("stockCollateOrder.submit")
    public StockCollateOrderDto submit(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        return stockCollateOrderService.submit(id);
    }

    @Operation(summary = "完成")
    @PostMapping("stockCollateOrder.completed")
    public StockCollateOrderDto completed(@Parameter(description = "盘点单ID") @RequestParam Long id) {
        return stockCollateOrderService.completed(id);
    }

    @Operation(summary = "保存盘点单明细")
    @PostMapping("stockCollateOrder.saveItems")
    public void saveItems(@Parameter(description = "盘点单ID") @RequestParam Long orderId,
                         @Valid @RequestBody List<StockCollateOrderSaveItemDto> itemDtos) {
        stockCollateOrderService.saveItems(orderId, itemDtos);
    }

    @Operation(summary = "删除盘点单明细")
    @PostMapping("stockCollateOrder.deleteItems")
    public void deleteItems(@Parameter(description = "盘点单ID") @RequestParam Long orderId,
                           @RequestBody List<Long> itemIds) {
        stockCollateOrderService.deleteItems(orderId, itemIds);
    }
}
