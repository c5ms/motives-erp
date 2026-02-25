package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseScheduleDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseReceiptQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseReceiptService;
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
@Tag(name = "采购收料单管理", description = "采购收料管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseReceiptController {

    private final MaterialPurchaseReceiptService materialPurchaseReceiptService;

    @Operation(summary = "保存")
    @PostMapping("materialPurchaseReceipt.save")
    public MaterialPurchaseReceiptDto save(@Valid @RequestBody MaterialPurchaseReceiptDto dto) {
        return materialPurchaseReceiptService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPurchaseReceipt.getById")
    public Optional<MaterialPurchaseReceiptDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseReceiptService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPurchaseReceipt.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseReceiptService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseReceipt.query")
    public PageResult<MaterialPurchaseReceiptDto> query(@ParameterObject MaterialPurchaseReceiptQuery query,
                                                        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseReceiptService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "快速搜索")
    @GetMapping("materialPurchaseReceipt.search")
    public PageResult<MaterialPurchaseReceiptDto> search(@Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        var result = materialPurchaseReceiptService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "查询可做收料单的物料采购计划")
    @GetMapping("materialPurchaseReceipt.listAvailablePurchase")
    public List<MaterialPurchaseScheduleDto> listAvailablePurchase(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        return materialPurchaseReceiptService.listAvailablePurchase(receiptId);
    }

    @Operation(summary = "从物料采购计划添加收料单条目")
    @PostMapping("materialPurchaseReceipt.addItemsFromPurchases")
    public MaterialPurchaseReceiptDto addItemsFromPurchases(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                            @RequestBody List<Long> purchaseIds) {
        return materialPurchaseReceiptService.addItemsFromPurchases(receiptId, purchaseIds);
    }

    @Operation(summary = "删除收料单条目")
    @PostMapping("materialPurchaseReceipt.removeItem")
    public MaterialPurchaseReceiptDto removeItem(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                 @Parameter(description = "收料单条目ID") @RequestParam Long itemId) {
        return materialPurchaseReceiptService.removeItem(receiptId, itemId);
    }

    @Operation(summary = "批量更新收料单条目")
    @PostMapping("materialPurchaseReceipt.updateItems")
    public MaterialPurchaseReceiptDto updateItems(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                  @Valid @RequestBody List<MaterialPurchaseReceiptItemDto> itemDtos) {
        return materialPurchaseReceiptService.updateItems(receiptId, itemDtos);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPurchaseReceipt.submit")
    public MaterialPurchaseReceiptDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseReceiptService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPurchaseReceipt.revoke")
    public MaterialPurchaseReceiptDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseReceiptService.revoke(id);
    }
}
