package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialPurchaseReceiptConverter;
import com.motiveschina.erp.application.converter.MaterialPurchaseReturnConverter;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReturnItemDto;
import com.motiveschina.erp.application.model.query.MaterialPurchaseReturnQuery;
import com.motiveschina.erp.application.service.MaterialPurchaseReturnService;
import com.motiveschina.erp.domain.material.receive.MaterialPurchaseReturnRepository;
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
@Tag(name = "采购退料单管理", description = "采购退料管理接口")
@RequiredArgsConstructor
public class MaterialPurchaseReturnController {

    private final MaterialPurchaseReturnService materialPurchaseReturnService;
    private final MaterialPurchaseReturnConverter materialPurchaseReturnConverter;
    private final MaterialPurchaseReceiptConverter materialPurchaseReceiptConverter;
    private final MaterialPurchaseReturnRepository materialPurchaseReturnRepository;

    @Operation(summary = "保存")
    @PostMapping("materialPurchaseReturn.save")
    public MaterialPurchaseReturnDto save(@Valid @RequestBody MaterialPurchaseReturnDto dto) {
        var materialPurchaseReturn = materialPurchaseReturnService.save(dto);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPurchaseReturn.getById")
    public Optional<MaterialPurchaseReturnDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPurchaseReturnRepository.findByIdWithItems(id).map(materialPurchaseReturnConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPurchaseReturn.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPurchaseReturnService.delete(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPurchaseReturn.query")
    public PageResult<MaterialPurchaseReturnDto> query(@ParameterObject MaterialPurchaseReturnQuery query,
                                                       @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPurchaseReturnService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(materialPurchaseReturnConverter::toDto);
    }

    @Operation(summary = "查询已生效的收料单列表")
    @GetMapping("materialPurchaseReturn.listEffectiveReceipts")
    public List<MaterialPurchaseReceiptDto> listEffectiveReceipts() {
        return materialPurchaseReturnService.listEffectiveReceipts().stream()
            .map(materialPurchaseReceiptConverter::toDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "根据收料单ID获取收料单详情")
    @GetMapping("materialPurchaseReturn.getReceiptById")
    public MaterialPurchaseReceiptDto getReceiptById(@Parameter(description = "收料单ID") @RequestParam Long receiptId) {
        var receipt = materialPurchaseReturnService.getReceiptWithItems(receiptId);
        return materialPurchaseReceiptConverter.toDto(receipt);
    }

    @Operation(summary = "查询收料单可退料条目列表")
    @GetMapping("materialPurchaseReturn.listReturnableReceiptItems")
    public List<MaterialPurchaseReturnItemDto> listReturnableReceiptItems(@Parameter(description = "退料单ID") @RequestParam Long returnId) {
        return materialPurchaseReturnService.listReturnableReceiptItems(returnId).stream()
            .map(materialPurchaseReturnConverter::toReturnableItemDto)
            .collect(Collectors.toList());
    }

    @Operation(summary = "从收料单条目添加退料单条目")
    @PostMapping("materialPurchaseReturn.addItemsFromReceiptItems")
    public MaterialPurchaseReturnDto addItemsFromReceiptItems(@Parameter(description = "退料单ID") @RequestParam Long returnId,
                                                              @Valid @RequestBody List<MaterialPurchaseReturnItemDto> itemDtos) {
        var materialPurchaseReturn = materialPurchaseReturnService.addItemsFromReceiptItems(returnId, itemDtos);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }

    @Operation(summary = "删除退料单条目")
    @PostMapping("materialPurchaseReturn.removeItem")
    public MaterialPurchaseReturnDto removeItem(@Parameter(description = "退料单ID") @RequestParam Long returnId,
                                                @Parameter(description = "退料单条目ID") @RequestParam Long itemId) {
        var materialPurchaseReturn = materialPurchaseReturnService.removeItem(returnId, itemId);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }

    @Operation(summary = "批量更新退料单条目")
    @PostMapping("materialPurchaseReturn.updateItems")
    public MaterialPurchaseReturnDto updateItems(@Parameter(description = "退料单ID") @RequestParam Long returnId,
                                                  @Valid @RequestBody List<MaterialPurchaseReturnItemDto> itemDtos) {
        var materialPurchaseReturn = materialPurchaseReturnService.updateItems(returnId, itemDtos);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }

    @Operation(summary = "提交")
    @PostMapping("materialPurchaseReturn.submit")
    public MaterialPurchaseReturnDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var materialPurchaseReturn = materialPurchaseReturnService.submit(id);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialPurchaseReturn.revoke")
    public MaterialPurchaseReturnDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var materialPurchaseReturn = materialPurchaseReturnService.revoke(id);
        return materialPurchaseReturnConverter.toDto(materialPurchaseReturn);
    }
}
