package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialRequirementConverter;
import com.motiveschina.erp.application.converter.PurchaseOrderConverter;
import com.motiveschina.erp.application.converter.SalesOrderMaterialConverter;
import com.motiveschina.erp.application.model.dto.PurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialDto;
import com.motiveschina.erp.application.model.query.PurchaseOrderQuery;
import com.motiveschina.erp.application.service.PurchaseOrderService;
import com.motiveschina.erp.domain.order.SalesOrderMaterialRepository;
import com.motiveschina.erp.domain.purchase.PurchaseOrderRepository;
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
@Tag(name = "采购单管理", description = "采购单的管理接口")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final PurchaseOrderConverter purchaseOrderConverter;
    private final MaterialRequirementConverter materialRequirementConverter;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SalesOrderMaterialRepository salesOrderMaterialRepository;
    private final SalesOrderMaterialConverter salesOrderMaterialConverter;

    @Operation(summary = "保存")
    @PostMapping("purchaseOrder.save")
    public PurchaseOrderDto save(@Valid @RequestBody PurchaseOrderDto dto) {
        var purchaseOrder = purchaseOrderService.save(dto);
        return purchaseOrderConverter.toDto(purchaseOrder);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseOrder.getById")
    public Optional<PurchaseOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseOrderConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseOrder.query")
    public PageResult<PurchaseOrderDto> query(@ParameterObject PurchaseOrderQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(purchaseOrderConverter::toDto);
    }



    @Operation(summary = "删除")
    @PostMapping("purchaseOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("purchaseOrder.submit")
    public PurchaseOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var purchaseOrder = purchaseOrderService.submit(id);
        return purchaseOrderConverter.toDto(purchaseOrder);
    }


    @Operation(summary = "查询可采购的物料")
    @GetMapping("purchaseOrder.listPurchasableMaterials")
    public List<SalesOrderMaterialDto> listPurchasableMaterials(@Parameter(description = "采购单ID") @RequestParam Long purchaseOrderId) {
        var purchaseOrder = purchaseOrderRepository.require(purchaseOrderId);
        var materials = salesOrderMaterialRepository.listPurchasableMaterials(purchaseOrder.getCustomer().getId(), purchaseOrder.getStyleNo());
        return materials.stream().map(salesOrderMaterialConverter::toDto).toList();
    }

    @Operation(summary = "添加采购物料")
    @PostMapping("purchaseOrder.addItems")
    public PurchaseOrderDto addItems(@Parameter(description = "采购单ID") @RequestParam Long purchaseOrderId,
                                     @RequestBody List<Long> salesOrderMaterialIds) {
        purchaseOrderService.addItems(purchaseOrderId, salesOrderMaterialIds);
        return purchaseOrderConverter.toDto(purchaseOrderRepository.require(purchaseOrderId));
    }

}
