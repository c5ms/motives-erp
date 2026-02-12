package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseConverter;
import com.motiveschina.erp.application.converter.ProductionMaterialReceiptConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialReceiptQuery;
import com.motiveschina.erp.application.service.ProductionMaterialReceiptService;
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
import java.util.stream.Collectors;

@RestController
@Tag(name = "生产收料单管理", description = "生产收料（生产领料）管理接口，与生产核料呼应")
@RequiredArgsConstructor
public class ProductionMaterialReceiptController {

    private final ProductionMaterialReceiptService productionMaterialReceiptService;
    private final ProductionMaterialReceiptConverter productionMaterialReceiptConverter;
    private final MaterialPurchaseConverter materialPurchaseConverter;

    @Operation(summary = "保存")
    @PostMapping("productionMaterialReceipt.save")
    public ProductionMaterialReceiptDto save(@Valid @RequestBody ProductionMaterialReceiptDto dto) {
        var receipt = productionMaterialReceiptService.save(dto);
        return productionMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("productionMaterialReceipt.getById")
    public Optional<ProductionMaterialReceiptDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return productionMaterialReceiptConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("productionMaterialReceipt.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        productionMaterialReceiptService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("productionMaterialReceipt.query")
    public PageResult<ProductionMaterialReceiptDto> query(@ParameterObject ProductionMaterialReceiptQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionMaterialReceiptService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(productionMaterialReceiptConverter::toDto);
    }

    @Operation(summary = "查询可做收料单的物料采购计划")
    @GetMapping("productionMaterialReceipt.queryAvailableSchedules")
    public List<MaterialPurchaseDto> queryAvailableSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        var result = productionMaterialReceiptService.queryAvailableSchedules(receiptId);
        return result.stream()
            .map(materialPurchaseConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从物料采购计划添加收料单条目")
    @PostMapping("productionMaterialReceipt.addItemsFromSchedules")
    public ProductionMaterialReceiptDto addItemsFromSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                    @RequestBody List<Long> scheduleIds) {
        var receipt = productionMaterialReceiptService.addItemsFromSchedules(receiptId, scheduleIds);
        return productionMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "删除收料单条目")
    @PostMapping("productionMaterialReceipt.removeItem")
    public ProductionMaterialReceiptDto removeItem(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                         @Parameter(description = "收料单条目ID") @RequestParam Long itemId) {
        var receipt = productionMaterialReceiptService.removeItem(receiptId, itemId);
        return productionMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "批量更新收料单条目")
    @PostMapping("productionMaterialReceipt.updateItems")
    public ProductionMaterialReceiptDto updateItems(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                          @Valid @RequestBody List<ProductionMaterialReceiptItemDto> itemDtos) {
        var receipt = productionMaterialReceiptService.updateItems(receiptId, itemDtos);
        return productionMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "提交")
    @PostMapping("productionMaterialReceipt.submit")
    public ProductionMaterialReceiptDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = productionMaterialReceiptService.submit(id);
        return productionMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "撤销")
    @PostMapping("productionMaterialReceipt.revoke")
    public ProductionMaterialReceiptDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = productionMaterialReceiptService.revoke(id);
        return productionMaterialReceiptConverter.toDto(receipt);
    }
}
