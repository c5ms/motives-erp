package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.TransportFeeDto;
import com.motiveschina.erp.application.model.dto.TransportOrderDto;
import com.motiveschina.erp.application.model.query.TransportOrderQuery;
import com.motiveschina.erp.application.service.TransportOrderService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "运输委托单", description = "运输委托单查询、创建、保存接口")
@RequiredArgsConstructor
public class TransportOrderController {

    private final TransportOrderService transportOrderService;

    @Operation(summary = "分页查询运输委托单")
    @GetMapping("transportOrder.query")
    public PageResult<TransportOrderDto> query(@ParameterObject TransportOrderQuery query,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = transportOrderService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "搜索运输委托单")
    @GetMapping("transportOrder.search")
    public List<TransportOrderDto> search(@Parameter(description = "关键词") @RequestParam String keyword) {
        return transportOrderService.search(keyword);
    }

    @Operation(summary = "根据ID获取运输委托单")
    @GetMapping("transportOrder.getById")
    public TransportOrderDto getById(@Parameter(description = "ID") @RequestParam Long id) {
        return transportOrderService.getById(id);
    }

    @Operation(summary = "保存运输委托单（新建或更新）")
    @PostMapping("transportOrder.save")
    public TransportOrderDto save(@RequestBody TransportOrderDto dto) {
        return transportOrderService.save(dto);
    }

    @Operation(summary = "删除运输委托单")
    @PostMapping("transportOrder.delete")
    public void delete(@Parameter(description = "运输委托单ID") @RequestParam Long id) {
        transportOrderService.delete(id);
    }

    @Operation(summary = "完成运输委托单")
    @PostMapping("transportOrder.complete")
    public TransportOrderDto complete(@Parameter(description = "运输委托单ID") @RequestParam Long id) {
        return transportOrderService.complete(id, null);
    }

    @Operation(summary = "撤销运输委托单")
    @PostMapping("transportOrder.revoke")
    public TransportOrderDto revoke(@Parameter(description = "运输委托单ID") @RequestParam Long id) {
        return transportOrderService.revoke(id);
    }

    @Operation(summary = "查询运输委托单费用列表")
    @GetMapping("transportOrder.findFees")
    public List<TransportFeeDto> findFees(@Parameter(description = "运输委托单ID") @RequestParam Long orderId) {
        return transportOrderService.findFees(orderId);
    }

    @Operation(summary = "批量保存运输委托单费用")
    @PostMapping("transportOrder.saveFees")
    public List<TransportFeeDto> saveFees(@Parameter(description = "运输委托单ID") @RequestParam Long orderId,
                                          @RequestBody List<TransportFeeDto> fees) {
        return transportOrderService.saveFees(orderId, fees);
    }

    @Operation(summary = "添加运输委托单费用")
    @PostMapping("transportOrder.addFee")
    public TransportFeeDto addFee(@Parameter(description = "运输委托单ID") @RequestParam Long orderId,
                                  @RequestBody TransportFeeDto fee) {
        return transportOrderService.addFee(orderId, fee);
    }

    @Operation(summary = "更新运输委托单费用")
    @PostMapping("transportOrder.updateFee")
    public TransportFeeDto updateFee(@Parameter(description = "运输委托单ID") @RequestParam Long orderId,
                                     @Parameter(description = "费用ID") @RequestParam Long feeId,
                                     @RequestBody TransportFeeDto fee) {
        return transportOrderService.updateFee(orderId, feeId, fee);
    }

    @Operation(summary = "删除运输委托单费用")
    @PostMapping("transportOrder.removeFee")
    public void removeFee(@Parameter(description = "运输委托单ID") @RequestParam Long orderId,
                          @Parameter(description = "费用ID") @RequestParam Long feeId) {
        transportOrderService.removeFee(orderId, feeId);
    }
}