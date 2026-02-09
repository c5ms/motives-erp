package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseConverter;
import com.motiveschina.erp.application.converter.MaterialReceiptConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptItemDto;
import com.motiveschina.erp.application.model.query.MaterialReceiptQuery;
import com.motiveschina.erp.application.service.MaterialReceiptService;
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
@Tag(name = "收料单管理", description = "收料单的管理接口")
@RequiredArgsConstructor
public class MaterialReceiptController {

    private final MaterialReceiptService materialReceiptService;
    private final MaterialReceiptConverter materialReceiptConverter;
    private final MaterialPurchaseConverter materialPurchaseConverter;

    @Operation(summary = "保存")
    @PostMapping("materialReceipt.save")
    public MaterialReceiptDto save(@Valid @RequestBody MaterialReceiptDto dto) {
        var receipt = materialReceiptService.save(dto);
        return materialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialReceipt.getById")
    public Optional<MaterialReceiptDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialReceiptConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialReceipt.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialReceiptService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialReceipt.query")
    public PageResult<MaterialReceiptDto> query(@ParameterObject MaterialReceiptQuery query,
                                                @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialReceiptService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialReceiptConverter::toDto);
    }

    @Operation(summary = "查询可做收料单的物料采购计划")
    @GetMapping("materialReceipt.queryAvailableSchedules")
    public List<MaterialPurchaseDto> queryAvailableSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        var result = materialReceiptService.queryAvailableSchedules(receiptId);
        return result.stream()
            .map(materialPurchaseConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从物料采购计划添加收料单条目")
    @PostMapping("materialReceipt.addItemsFromSchedules")
    public MaterialReceiptDto addItemsFromSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                    @RequestBody List<Long> scheduleIds) {
        var receipt = materialReceiptService.addItemsFromSchedules(receiptId, scheduleIds);
        return materialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "删除收料单条目")
    @PostMapping("materialReceipt.removeItem")
    public MaterialReceiptDto removeItem(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                         @Parameter(description = "收料单条目ID") @RequestParam Long itemId) {
        var receipt = materialReceiptService.removeItem(receiptId, itemId);
        return materialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "批量更新收料单条目")
    @PostMapping("materialReceipt.updateItems")
    public MaterialReceiptDto updateItems(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                          @Valid @RequestBody List<MaterialReceiptItemDto> itemDtos) {
        var receipt = materialReceiptService.updateItems(receiptId, itemDtos);
        return materialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "提交")
    @PostMapping("materialReceipt.submit")
    public MaterialReceiptDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = materialReceiptService.submit(id);
        return materialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialReceipt.revoke")
    public MaterialReceiptDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = materialReceiptService.revoke(id);
        return materialReceiptConverter.toDto(receipt);
    }
}
