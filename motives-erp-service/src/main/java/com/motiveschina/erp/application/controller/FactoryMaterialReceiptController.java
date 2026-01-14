package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.FactoryMaterialReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialScheduleConverter;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.FactoryMaterialReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialScheduleDto;
import com.motiveschina.erp.application.model.query.FactoryMaterialReceiptQuery;
import com.motiveschina.erp.application.service.FactoryMaterialReceiptService;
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
@Tag(name = "工厂收料单管理", description = "工厂收料单的管理接口")
@RequiredArgsConstructor
public class FactoryMaterialReceiptController {

    private final FactoryMaterialReceiptService factoryMaterialReceiptService;
    private final FactoryMaterialReceiptConverter factoryMaterialReceiptConverter;
    private final MaterialScheduleConverter materialScheduleConverter;

    @Operation(summary = "保存")
    @PostMapping("factoryMaterialReceipt.save")
    public FactoryMaterialReceiptDto save(@Valid @RequestBody FactoryMaterialReceiptDto dto) {
        var receipt = factoryMaterialReceiptService.save(dto);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("factoryMaterialReceipt.getById")
    public Optional<FactoryMaterialReceiptDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return factoryMaterialReceiptConverter.toDto(id);
    }

    @Operation(summary = "删除")
    @PostMapping("factoryMaterialReceipt.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        factoryMaterialReceiptService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("factoryMaterialReceipt.query")
    public PageResult<FactoryMaterialReceiptDto> query(@ParameterObject FactoryMaterialReceiptQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = factoryMaterialReceiptService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(factoryMaterialReceiptConverter::toDto);
    }

    @Operation(summary = "查询可做收料单的物料采购计划")
    @GetMapping("factoryMaterialReceipt.queryAvailableSchedules")
    public List<MaterialScheduleDto> queryAvailableSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        var result = factoryMaterialReceiptService.queryAvailableSchedules(receiptId);
        return result.stream()
            .map(materialScheduleConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从物料采购计划添加收料单条目")
    @PostMapping("factoryMaterialReceipt.addItemsFromSchedules")
    public FactoryMaterialReceiptDto addItemsFromSchedules(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                           @RequestBody List<Long> scheduleIds) {
        var receipt = factoryMaterialReceiptService.addItemsFromSchedules(receiptId, scheduleIds);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "删除收料单条目")
    @PostMapping("factoryMaterialReceipt.removeItem")
    public FactoryMaterialReceiptDto removeItem(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                               @Parameter(description = "收料单条目ID") @RequestParam Long itemId) {
        var receipt = factoryMaterialReceiptService.removeItem(receiptId, itemId);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "批量更新收料单条目")
    @PostMapping("factoryMaterialReceipt.updateItems")
    public FactoryMaterialReceiptDto updateItems(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                @Valid @RequestBody List<FactoryMaterialReceiptItemDto> itemDtos) {
        var receipt = factoryMaterialReceiptService.updateItems(receiptId, itemDtos);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "提交")
    @PostMapping("factoryMaterialReceipt.submit")
    public FactoryMaterialReceiptDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = factoryMaterialReceiptService.submit(id);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "撤销")
    @PostMapping("factoryMaterialReceipt.revoke")
    public FactoryMaterialReceiptDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var receipt = factoryMaterialReceiptService.revoke(id);
        return factoryMaterialReceiptConverter.toDto(receipt);
    }
}
