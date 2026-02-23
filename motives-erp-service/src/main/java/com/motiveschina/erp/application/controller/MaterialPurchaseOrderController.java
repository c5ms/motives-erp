package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseOrderItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseOrderQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseOrderService;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "物料采购单管理")
@RequiredArgsConstructor
public class MaterialPurchaseOrderController {

    private final MaterialPurchaseOrderService materialPurchaseOrderService;

    @Operation(summary = "保存")
    @PostMapping("materialPurchaseOrder.save")
    public MaterialPurchaseOrderDto save(@Validated @RequestBody MaterialPurchaseOrderDto dto) {
        return materialPurchaseOrderService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPurchaseOrder.getById")
    public Optional<MaterialPurchaseOrderDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseOrderService.getById(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialPurchaseOrder.getByNo")
    public Optional<MaterialPurchaseOrderDto> getByNo(@Parameter(description = "采购单号") @RequestParam OrderNo no) {
        return materialPurchaseOrderService.getByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseOrder.query")
    public PageResult<MaterialPurchaseOrderDto> query(@ParameterObject MaterialPurchaseOrderQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseOrderService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("materialPurchaseOrder.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseOrderService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPurchaseOrder.submit")
    public MaterialPurchaseOrderDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseOrderService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPurchaseOrder.revoke")
    public MaterialPurchaseOrderDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseOrderService.revoke(id);
    }

    @Operation(summary = "保存明细")
    @PostMapping("materialPurchaseOrder.saveItem")
    public MaterialPurchaseOrderItemDto saveItem(@Parameter(description = "采购单ID") @RequestParam Long orderId,
                                                 @Validated @RequestBody MaterialPurchaseOrderItemDto itemDto) {
        return materialPurchaseOrderService.saveItem(orderId, itemDto);
    }

    @Operation(summary = "删除明细")
    @PostMapping("materialPurchaseOrder.deleteItem")
    public void deleteItem(@Parameter(description = "采购单ID") @RequestParam Long orderId,
                           @Parameter(description = "明细ID") @RequestParam Long itemId) {
        materialPurchaseOrderService.deleteItem(orderId, itemId);
    }
}
