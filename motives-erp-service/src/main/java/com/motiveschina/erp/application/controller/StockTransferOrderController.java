package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.StockTransferOrderConfirmCommand;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.StockTransferOrderDto;
import com.motiveschina.erp.application.model.query.StockTransferOrderQuery;
import com.motiveschina.erp.application.service.StockTransferOrderService;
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
@RequiredArgsConstructor
@Tag(name = "库存v2调拨单管理", description = "库存v2调拨单管理接口")
public class StockTransferOrderController {

    private final StockTransferOrderService stockTransferOrderService;

    @Operation(summary = "保存")
    @PostMapping("stockTransferOrder.save")
    public StockTransferOrderDto save(@Valid @RequestBody StockTransferOrderDto dto) {
        return stockTransferOrderService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("stockTransferOrder.getById")
    public Optional<StockTransferOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return stockTransferOrderService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("stockTransferOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        stockTransferOrderService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("stockTransferOrder.query")
    public PageResult<StockTransferOrderDto> query(@ParameterObject StockTransferOrderQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = stockTransferOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询调拨单已绑定的物料调拨计划")
    @GetMapping("stockTransferOrder.listSchedules")
    public List<MaterialTransferScheduleDto> listSchedules(@Parameter(description = "调拨单ID") @RequestParam Long orderId) {
        return stockTransferOrderService.listSchedules(orderId);
    }

    @Operation(summary = "查询可加入调拨单的物料调拨计划")
    @GetMapping("stockTransferOrder.queryAvailableSchedules")
    public List<MaterialTransferScheduleDto> queryAvailableSchedules(@Parameter(description = "调拨单ID") @RequestParam Long orderId) {
        return stockTransferOrderService.queryAvailableSchedules(orderId);
    }

    @Operation(summary = "从物料调拨计划加入调拨单")
    @PostMapping("stockTransferOrder.addItemsFromSchedules")
    public StockTransferOrderDto addItemsFromSchedules(@Parameter(description = "调拨单ID") @RequestParam Long orderId,
                                                       @RequestBody List<Long> scheduleIds) {
        return stockTransferOrderService.addItemsFromSchedules(orderId, scheduleIds);
    }

    @Operation(summary = "从调拨单移除物料调拨计划")
    @PostMapping("stockTransferOrder.removeItem")
    public StockTransferOrderDto removeItem(@Parameter(description = "调拨单ID") @RequestParam Long orderId,
                                            @Parameter(description = "物料调拨计划ID") @RequestParam Long scheduleId) {
        return stockTransferOrderService.removeItem(orderId, scheduleId);
    }

    @Operation(summary = "确认调拨单（扣减源库存、关联产线物料需求并置为生效）")
    @PostMapping("stockTransferOrder.confirm")
    public StockTransferOrderDto confirm(
        @Parameter(description = "调拨单ID") @RequestParam Long orderId,
        @RequestBody(required = false) StockTransferOrderConfirmCommand command) {
        return stockTransferOrderService.confirm(orderId, command);
    }

    @Operation(summary = "撤销调拨单（回滚源库存并置为已撤销）")
    @PostMapping("stockTransferOrder.revoke")
    public StockTransferOrderDto revoke(@Parameter(description = "调拨单ID") @RequestParam Long orderId) {
        return stockTransferOrderService.revoke(orderId);
    }
}
