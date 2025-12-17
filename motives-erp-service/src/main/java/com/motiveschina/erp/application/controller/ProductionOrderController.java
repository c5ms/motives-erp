package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.ProductionContractConverter;
import com.motiveschina.erp.application.converter.ProductionOrderConverter;
import com.motiveschina.erp.application.converter.ProductionOrderItemConverter;
import com.motiveschina.erp.application.converter.ProductionPlanConverter;
import com.motiveschina.erp.application.model.dto.ProductionContractDto;
import com.motiveschina.erp.application.model.dto.ProductionOrderDto;
import com.motiveschina.erp.application.model.dto.ProductionOrderItemDto;
import com.motiveschina.erp.application.model.dto.ProductionPlanDto;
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

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "加工单管理", description = "加工单的管理接口")
@RequiredArgsConstructor
public class ProductionOrderController {

    private final ProductionOrderService productionOrderService;
    private final ProductionOrderConverter productionOrderConverter;
    private final ProductionOrderItemConverter productionOrderItemConverter;
    private final ProductionPlanConverter productionPlanConverter;
    private final ProductionContractConverter productionContractConverter;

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

    @Operation(summary = "撤销")
    @PostMapping("productionOrder.revoke")
    public ProductionOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var order = productionOrderService.revoke(id);
        return productionOrderConverter.toDto(order);
    }

    @Operation(summary = "删除")
    @PostMapping("productionOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        productionOrderService.delete(id);
    }

    @Operation(summary = "根据生产计划添加加工项")
    @PostMapping("productionOrder.addItemsFromPlans")
    public List<ProductionOrderItemDto> addItemsFromPlans(
            @Parameter(description = "加工单ID") @RequestParam Long orderId,
            @RequestBody List<Long> planIds) {
        var items = productionOrderService.addItemsFromPlans(orderId, planIds);
        return items.stream().map(productionOrderItemConverter::toDto).toList();
    }

    @Operation(summary = "查询加工项列表")
    @GetMapping("productionOrder.listItems")
    public List<ProductionOrderItemDto> listItems(
            @Parameter(description = "加工单ID") @RequestParam Long orderId) {
        var items = productionOrderService.listItems(orderId);
        return items.stream().map(productionOrderItemConverter::toDto).toList();
    }

    @Operation(summary = "删除加工项")
    @PostMapping("productionOrder.deleteItems")
    public void deleteItems(@RequestBody List<Long> itemIds) {
        productionOrderService.deleteItems(itemIds);
    }

    @Operation(summary = "保存加工项")
    @PostMapping("productionOrder.saveItem")
    public ProductionOrderItemDto saveItem(@RequestBody ProductionOrderItemDto itemDto) {
        var item = productionOrderService.saveItem(itemDto);
        return productionOrderItemConverter.toDto(item);
    }

    @Operation(summary = "列出可用生产计划")
    @GetMapping("productionOrder.listAvailableProductionPlans")
    public List<ProductionPlanDto> listAvailableProductionPlans(@Parameter(description = "加工单ID") @RequestParam Long orderId) {
        return productionOrderService.listAvailableProductionPlans(orderId)
            .stream()
            .map(productionPlanConverter::toDto)
            .toList();
    }

    @Operation(summary = "保存加工合同")
    @PostMapping("productionOrder.saveContract")
    public ProductionContractDto saveContract(
            @Parameter(description = "加工单ID") @RequestParam Long orderId,
            @Valid @RequestBody ProductionContractDto contractDto) {
        var contract = productionOrderService.saveContract(orderId, contractDto);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "提交加工合同")
    @PostMapping("productionOrder.submitContract")
    public ProductionContractDto submitContract(@Parameter(description = "加工单ID") @RequestParam Long orderId) {
        var contract = productionOrderService.submitContract(orderId);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "撤销加工合同")
    @PostMapping("productionOrder.revokeContract")
    public ProductionContractDto revokeContract(@Parameter(description = "加工单ID") @RequestParam Long orderId) {
        var contract = productionOrderService.revokeContract(orderId);
        return productionContractConverter.toDto(contract);
    }

    @Operation(summary = "重新生成加工合同文件")
    @PostMapping("productionOrder.regenerateContract")
    public ProductionContractDto regenerateContract(@Parameter(description = "加工单ID") @RequestParam Long orderId) throws Exception {
        var contract = productionOrderService.regenerateContract(orderId);
        return productionContractConverter.toDto(contract);
    }

}
