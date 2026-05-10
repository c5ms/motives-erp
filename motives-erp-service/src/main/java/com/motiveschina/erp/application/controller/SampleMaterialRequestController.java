package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SampleMaterialRequestDto;
import com.motiveschina.erp.application.service.SampleMaterialRequestService;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.develop.material.SampleMaterialPurchaseStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialReceiveStatus;
import com.motiveschina.erp.domain.develop.material.SampleMaterialRequestType;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "样料申请单管理", description = "样料申请单管理接口")
@RequiredArgsConstructor
public class SampleMaterialRequestController {

    private final SampleMaterialRequestService sampleMaterialRequestService;

    @Operation(summary = "创建样料申请单")
    @PostMapping("sampleMaterialRequest.create")
    public SampleMaterialRequestDto create(
        @Parameter(description = "样品单ID") @RequestParam Long sampleOrderId,
        @Parameter(description = "BOM明细ID") @RequestParam Long sampleBomId,
        @Parameter(description = "申请类型") @RequestParam SampleMaterialRequestType requestType) {
        return sampleMaterialRequestService.create(sampleOrderId, sampleBomId, requestType);
    }

    @Operation(summary = "保存")
    @PostMapping("sampleMaterialRequest.save")
    public SampleMaterialRequestDto save(@Validated @RequestBody SampleMaterialRequestDto dto) {
        return sampleMaterialRequestService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("sampleMaterialRequest.getById")
    public Optional<SampleMaterialRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleMaterialRequestService.getById(id);
    }

    @Operation(summary = "根据样品单ID获取列表")
    @GetMapping("sampleMaterialRequest.getBySampleOrderId")
    public List<SampleMaterialRequestDto> getBySampleOrderId(@Parameter(description = "样品单ID") @RequestParam Long sampleOrderId) {
        return sampleMaterialRequestService.getBySampleOrderId(sampleOrderId);
    }

    @Operation(summary = "分页查询")
    @GetMapping("sampleMaterialRequest.query")
    public PageResult<SampleMaterialRequestDto> query(
        @Parameter(description = "关键字") @RequestParam(required = false) String keyword,
        @Parameter(description = "物料分类") @RequestParam(required = false) MaterialCategory category,
        @Parameter(description = "采购状态") @RequestParam(required = false) SampleMaterialPurchaseStatus purchaseStatus,
        @Parameter(description = "收货状态") @RequestParam(required = false) SampleMaterialReceiveStatus receiveStatus,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sampleMaterialRequestService.query(keyword, category, purchaseStatus, receiveStatus, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "更新采购数量")
    @PostMapping("sampleMaterialRequest.updatePurchaseQty")
    public SampleMaterialRequestDto updatePurchaseQty(
        @Parameter(description = "ID") @RequestParam Long id,
        @Parameter(description = "采购数量") @RequestParam BigDecimal purchaseQty) {
        return sampleMaterialRequestService.updatePurchaseQty(id, purchaseQty);
    }

    @Operation(summary = "标记已采购")
    @PostMapping("sampleMaterialRequest.markPurchased")
    public SampleMaterialRequestDto markPurchased(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleMaterialRequestService.markPurchased(id);
    }

    @Operation(summary = "标记已收货")
    @PostMapping("sampleMaterialRequest.markReceived")
    public SampleMaterialRequestDto markReceived(
        @Parameter(description = "ID") @RequestParam Long id,
        @Parameter(description = "收货数量") @RequestParam BigDecimal receivedQty) {
        return sampleMaterialRequestService.markReceived(id, receivedQty);
    }

    @Operation(summary = "标记已完成")
    @PostMapping("sampleMaterialRequest.markCompleted")
    public SampleMaterialRequestDto markCompleted(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleMaterialRequestService.markCompleted(id);
    }

    @Operation(summary = "快速完成")
    @PostMapping("sampleMaterialRequest.quickComplete")
    public SampleMaterialRequestDto quickComplete(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleMaterialRequestService.quickComplete(id);
    }

    @Operation(summary = "取消完成")
    @PostMapping("sampleMaterialRequest.cancelCompleted")
    public SampleMaterialRequestDto cancelCompleted(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleMaterialRequestService.cancelCompleted(id);
    }
}
