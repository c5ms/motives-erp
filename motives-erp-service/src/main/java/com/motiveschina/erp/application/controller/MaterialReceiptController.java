package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.command.MaterialBatchAddCommand;
import com.motiveschina.erp.application.model.command.MaterialBatchUpdateCommand;
import com.motiveschina.erp.application.model.command.MaterialPrepareBatchAddCommand;
import com.motiveschina.erp.application.model.command.MaterialReceiptDeliverySaveCommand;
import com.motiveschina.erp.application.model.command.MaterialReceiptSaveCommand;
import com.motiveschina.erp.application.model.dto.MaterialBatchDto;
import com.motiveschina.erp.application.model.dto.MaterialReceiptDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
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

@RestController
@Tag(name = "物料收货单管理", description = "物料收货管理接口")
@RequiredArgsConstructor
public class MaterialReceiptController {

    private final MaterialReceiptService materialReceiptService;

    @Operation(summary = "保存")
    @PostMapping("materialReceipt.save")
    public MaterialReceiptDto save(@Valid @RequestBody MaterialReceiptSaveCommand command) {
        return materialReceiptService.save(command);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialReceipt.getById")
    public Optional<MaterialReceiptDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialReceiptService.getById(id);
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
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "快速搜索")
    @GetMapping("materialReceipt.search")
    public PageResult<MaterialReceiptDto> search(@Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        var result = materialReceiptService.search(keyword, Pageable.ofSize(20));
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "添加大货物料批次")
    @PostMapping("materialReceipt.addBatch")
    public MaterialReceiptDto addBatch(@Valid @RequestBody MaterialBatchAddCommand command) {
        return materialReceiptService.addBatch(command);
    }

    @Operation(summary = "添加备料物料批次")
    @PostMapping("materialReceipt.addPrepareBatch")
    public MaterialReceiptDto addPrepareBatch(@Valid @RequestBody MaterialPrepareBatchAddCommand command) {
        return materialReceiptService.addPrepareBatch(command);
    }

    @Operation(summary = "删除批次")
    @PostMapping("materialReceipt.removeBatch")
    public MaterialReceiptDto removeBatch(@Parameter(description = "收料单ID") @RequestParam Long receiptId,
                                          @Parameter(description = "批次ID") @RequestParam Long batchId) {
        return materialReceiptService.removeBatch(receiptId, batchId);
    }

    @Operation(summary = "更新批次")
    @PostMapping("materialReceipt.updateBatches")
    public List<MaterialBatchDto> updateBatches(@Valid @RequestBody MaterialBatchUpdateCommand command) {
        return materialReceiptService.updateBatches(command);
    }

    @Operation(summary = "提交")
    @PostMapping("materialReceipt.submit")
    public MaterialReceiptDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialReceiptService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("materialReceipt.revoke")
    public MaterialReceiptDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return materialReceiptService.revoke(id);
    }

    @Operation(summary = "收货")
    @PostMapping("materialReceipt.receive")
    public MaterialReceiptDto receive(@Parameter(description = "ID") @RequestParam Long id) {
        return materialReceiptService.receive(id);
    }

    @Operation(summary = "查询可选的产线物料需求")
    @GetMapping("materialReceipt.listAvailableProductionMaterialRequests")
    public List<ProductionMaterialRequestDto> listAvailableProductionMaterialRequests(
        @Parameter(description = "采购单条目ID") @RequestParam Long purchaseOrderEntryId) {
        return materialReceiptService.listAvailableProductionMaterialRequests(purchaseOrderEntryId);
    }

    @Operation(summary = "保存发货信息")
    @PostMapping("materialReceipt.saveDeliveryInfos")
    public MaterialReceiptDto saveDeliveryInfos(@Valid @RequestBody MaterialReceiptDeliverySaveCommand command) {
        return materialReceiptService.saveDeliveryInfos(command);
    }
}
