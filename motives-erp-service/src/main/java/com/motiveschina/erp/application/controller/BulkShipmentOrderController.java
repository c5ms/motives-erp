package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.CreateExportOrderFromBulkShipmentOrderCommand;
import com.motiveschina.erp.application.model.dto.BulkShipmentDto;
import com.motiveschina.erp.application.model.dto.ExportOrderDto;
import com.motiveschina.erp.application.model.dto.BulkShipmentOrderDto;
import com.motiveschina.erp.application.model.query.BulkShipmentOrderQuery;
import com.motiveschina.erp.application.service.BulkShipmentOrderService;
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
@Tag(name = "成衣走货单", description = "成衣走货单查询、创建、保存接口")

@RequiredArgsConstructor
public class BulkShipmentOrderController {

    private final BulkShipmentOrderService bulkShipmentOrderService;

    @Operation(summary = "搜索成衣走货单")
    @GetMapping("bulkShipmentOrder.search")
    public List<BulkShipmentOrderDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return bulkShipmentOrderService.search(keyword);
    }

    @Operation(summary = "根据ID获取成衣走货单")
    @GetMapping("bulkShipmentOrder.getById")
    public Optional<BulkShipmentOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(bulkShipmentOrderService.getById(id));
    }

    @Operation(summary = "分页查询成衣走货单")
    @GetMapping("bulkShipmentOrder.query")
    public PageResult<BulkShipmentOrderDto> query(@ParameterObject BulkShipmentOrderQuery query,
                                                  @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = bulkShipmentOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存成衣走货单（新建或更新）")
    @PostMapping("bulkShipmentOrder.save")
    public BulkShipmentOrderDto save(@RequestBody BulkShipmentOrderDto dto) {
        return bulkShipmentOrderService.save(dto);
    }

    @Operation(summary = "删除成衣走货单")
    @PostMapping("bulkShipmentOrder.delete")
    public void delete(@Parameter(description = "成衣走货单ID") @RequestParam Long orderId) {
        bulkShipmentOrderService.delete(orderId);
    }

    @Operation(summary = "完成成衣走货单（出货中→已完成）")
    @PostMapping("bulkShipmentOrder.complete")
    public BulkShipmentOrderDto complete(@Parameter(description = "成衣走货单ID") @RequestParam Long id) {
        return bulkShipmentOrderService.complete(id);
    }

    @Operation(summary = "撤销成衣走货单（已完成→出货中）")
    @PostMapping("bulkShipmentOrder.revoke")
    public BulkShipmentOrderDto revoke(@Parameter(description = "成衣走货单ID") @RequestParam Long orderId) {
        return bulkShipmentOrderService.revoke(orderId);
    }

    @Operation(summary = "从成衣走货单创建出口单")
    @PostMapping("shipment-orders/{id}/export-order")
    public ExportOrderDto createExportOrder(@Parameter(description = "成衣走货单ID") @PathVariable Long id,
                                             @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        var command = new CreateExportOrderFromBulkShipmentOrderCommand();
        command.setRemark(remark);
        return bulkShipmentOrderService.createExportOrder(id, command);
    }

    @Operation(summary = "查询关联的走货计划列表")
    @GetMapping("bulkShipmentOrder.listBulkShipments")
    public List<BulkShipmentDto> listBulkShipments(@Parameter(description = "成衣走货单ID") @RequestParam Long bulkShipmentOrderId) {
        return bulkShipmentOrderService.listBulkShipments(bulkShipmentOrderId);
    }

    @Operation(summary = "查询可添加的走货计划列表")
    @GetMapping("bulkShipmentOrder.listAvailableBulkShipments")
    public List<BulkShipmentDto> listAvailableBulkShipments(@Parameter(description = "成衣走货单ID") @RequestParam Long bulkShipmentOrderId) {
        return bulkShipmentOrderService.listAvailableBulkShipments(bulkShipmentOrderId);
    }

    @Operation(summary = "批量添加走货计划")
    @PostMapping("bulkShipmentOrder.addBulkShipments")
    public BulkShipmentOrderDto addBulkShipments(@Parameter(description = "成衣走货单ID") @RequestParam Long bulkShipmentOrderId,
                                                 @RequestBody List<Long> bulkIds) {
        return bulkShipmentOrderService.addBulkShipments(bulkShipmentOrderId, bulkIds);
    }

    @Operation(summary = "移除走货计划")
    @PostMapping("bulkShipmentOrder.removeBulkShipment")
    public BulkShipmentOrderDto removeBulkShipment(@Parameter(description = "成衣走货单ID") @RequestParam Long bulkShipmentOrderId,
                                                    @Parameter(description = "走货计划ID") @RequestParam Long bulkId) {
        return bulkShipmentOrderService.removeBulkShipment(bulkShipmentOrderId, bulkId);
    }
}
