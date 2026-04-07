package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseContractEntryDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptDto;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemAddRequest;
import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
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

import java.math.BigDecimal;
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

    @Operation(summary = "查询可做收料单的合同条目")
    @GetMapping("materialPurchaseReceipt.listAvailableContractEntries")
    public List<MaterialPurchaseContractEntryDto> listAvailableContractEntries(@Parameter(description = "收料单 ID") @RequestParam Long receiptId) {
        return materialPurchaseReceiptService.listAvailableContractEntries(receiptId);
    }

    @Operation(summary = "添加收料记录")
    @PostMapping("materialPurchaseReceipt.addItem")
    public MaterialPurchaseReceiptDto addItem(
        @Parameter(description = "收料单ID") @RequestParam Long receiptId,
        @Parameter(description = "合同条目ID") @RequestParam Long contractEntryId,
        @Parameter(description = "产线物料需求ID") @RequestParam Long productionMaterialRequestId,
        @Parameter(description = "发料数量") @RequestParam(required = false) BigDecimal dispatchQty) {
        return materialPurchaseReceiptService.addItem(receiptId, contractEntryId, productionMaterialRequestId, dispatchQty);
    }

    @Operation(summary = "添加备料物料收料记录")
    @PostMapping("materialPurchaseReceipt.addItemForPrepareMaterial")
    public MaterialPurchaseReceiptDto addItemForPrepareMaterial(
        @Parameter(description = "收料单ID") @RequestParam Long receiptId,
        @Parameter(description = "合同条目ID") @RequestParam Long contractEntryId,
        @Parameter(description = "收料工厂ID") @RequestParam Long factoryId,
        @Parameter(description = "收料数量") @RequestParam BigDecimal receiveQty) {
        return materialPurchaseReceiptService.addItemForPrepareMaterial(receiptId, contractEntryId, factoryId, receiveQty);
    }

    @Operation(summary = "批量添加收料记录")
    @PostMapping("materialPurchaseReceipt.addItems")
    public MaterialPurchaseReceiptDto addItems(
        @Parameter(description = "收料单ID") @RequestParam Long receiptId,
        @Parameter(description = "合同条目ID") @RequestParam Long contractEntryId,
        @RequestBody List<MaterialPurchaseReceiptItemAddRequest> requests) {
        return materialPurchaseReceiptService.addItems(receiptId, contractEntryId, requests);
    }

    @Operation(summary = "删除收料单条目")
    @PostMapping("materialPurchaseReceipt.removeItem")
    public MaterialPurchaseReceiptDto removeItem(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                                 @Parameter(description = "收料单条目ID") @RequestParam Long itemId) {
        return materialPurchaseReceiptService.removeItem(receiptId, itemId);
    }

    @Operation(summary = "批量更新收料单条目")
    @PostMapping("materialPurchaseReceipt.updateItems")
    public List<MaterialPurchaseReceiptItemDto> updateItems(@Parameter(description = "收料单 ID") @RequestParam Long receiptId,
                                                   @Valid @RequestBody List<MaterialPurchaseReceiptItemDto> itemDtoList) {
        return materialPurchaseReceiptService.updateItems(receiptId, itemDtoList);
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

    @Operation(summary = "查询可选的产线物料需求")
    @GetMapping("materialPurchaseReceipt.listAvailableProductionMaterialRequests")
    public List<ProductionMaterialRequestDto> listAvailableProductionMaterialRequests(
        @Parameter(description = "合同条目ID") @RequestParam Long contractEntryId) {
        return materialPurchaseReceiptService.listAvailableProductionMaterialRequests(contractEntryId);
    }

    @Operation(summary = "保存发货信息")
    @PostMapping("materialPurchaseReceipt.saveDeliveryInfos")
    public MaterialPurchaseReceiptDto saveDeliveryInfos(
        @Parameter(description = "收料单ID") @RequestParam Long receiptId,
        @RequestBody List<MaterialPurchaseReceiptDto.DeliveryInfo> deliveryInfos) {
        return materialPurchaseReceiptService.saveDeliveryInfos(receiptId, deliveryInfos);
    }
}