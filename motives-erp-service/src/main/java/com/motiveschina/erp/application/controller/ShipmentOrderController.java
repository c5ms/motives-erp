package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ShipmentFeeDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderDto;
import com.motiveschina.erp.application.model.dto.ShipmentOrderGoodDto;
import com.motiveschina.erp.application.model.query.ShipmentOrderQuery;
import com.motiveschina.erp.application.service.ShipmentOrderService;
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
@Tag(name = "出货单", description = "出货单查询、创建、保存接口")
@RequiredArgsConstructor
public class ShipmentOrderController {

    private final ShipmentOrderService shipmentOrderService;

    @Operation(summary = "搜索出货单")
    @GetMapping("shipmentOrder.search")
    public List<ShipmentOrderDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return shipmentOrderService.search(keyword);
    }

    @Operation(summary = "根据ID获取出货单")
    @GetMapping("shipmentOrder.getById")
    public Optional<ShipmentOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return Optional.ofNullable(shipmentOrderService.getById(id));
    }

    @Operation(summary = "分页查询出货单")
    @GetMapping("shipmentOrder.query")
    public PageResult<ShipmentOrderDto> query(@ParameterObject ShipmentOrderQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = shipmentOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "保存出货单（新建或更新）")
    @PostMapping("shipmentOrder.save")
    public ShipmentOrderDto save(@RequestBody ShipmentOrderDto dto) {
        return shipmentOrderService.save(dto);
    }

    @Operation(summary = "删除出货单（仅草稿可删）")
    @PostMapping("shipmentOrder.delete")
    public void delete(@Parameter(description = "出货单ID") @RequestParam Long orderId) {
        shipmentOrderService.delete(orderId);
    }

    @Operation(summary = "提交出货单（草稿→待订舱）")
    @PostMapping("shipmentOrder.submit")
    public ShipmentOrderDto submit(@Parameter(description = "出货单ID") @RequestParam Long id) {
        return shipmentOrderService.submit(id);
    }

    @Operation(summary = "批量保存商品明细")
    @PostMapping("shipmentOrder.saveGoods")
    public List<ShipmentOrderGoodDto> saveGoods(@Parameter(description = "出货单ID") @RequestParam Long orderId,
                                                  @RequestBody List<ShipmentOrderGoodDto> goods) {
        return shipmentOrderService.saveGoods(orderId, goods);
    }

    @Operation(summary = "批量删除商品明细")
    @PostMapping("shipmentOrder.deleteGoods")
    public void deleteGoods(@Parameter(description = "出货单ID") @RequestParam Long orderId,
                              @RequestBody List<Long> goodIds) {
        shipmentOrderService.deleteGoods(orderId, goodIds);
    }

    @Operation(summary = "安排进舱（待订舱→已订舱）")
    @PostMapping("shipmentOrder.markBooked")
    public ShipmentOrderDto markBooked(
        @Parameter(description = "出货单ID") @RequestParam Long id,
        @Parameter(description = "进舱编号") @RequestParam String loadingNo) {
        return shipmentOrderService.markBooked(id, loadingNo);
    }

    @Operation(summary = "标记已发货")
    @PostMapping("shipmentOrder.markShipped")
    public ShipmentOrderDto markShipped(@Parameter(description = "出货单ID") @RequestParam Long id) {
        return shipmentOrderService.markShipped(id);
    }

    @Operation(summary = "撤销（按状态逆向处理）")
    @PostMapping("shipmentOrder.revoke")
    public ShipmentOrderDto revoke(@Parameter(description = "出货单ID") @RequestParam Long orderId) {
        return shipmentOrderService.revoke(orderId);
    }

    @Operation(summary = "标记商品到仓")
    @PostMapping("shipmentOrder.markGoodStocked")
    public void markGoodStocked(@Parameter(description = "商品明细ID") @RequestParam Long goodId,
                                 @Parameter(description = "是否已到仓") @RequestParam Boolean isStocked) {
        shipmentOrderService.markGoodStocked(goodId, isStocked);
    }

    @Operation(summary = "查询出货单费用列表")
    @GetMapping("shipmentOrder.findFees")
    public List<ShipmentFeeDto> findFees(@Parameter(description = "出货单ID") @RequestParam Long orderId) {
        return shipmentOrderService.findFees(orderId);
    }

    @Operation(summary = "保存出货单费用列表")
    @PostMapping("shipmentOrder.saveFees")
    public List<ShipmentFeeDto> saveFees(@Parameter(description = "出货单ID") @RequestParam Long orderId,
                                          @RequestBody List<ShipmentFeeDto> fees) {
        return shipmentOrderService.saveFees(orderId, fees);
    }
}
