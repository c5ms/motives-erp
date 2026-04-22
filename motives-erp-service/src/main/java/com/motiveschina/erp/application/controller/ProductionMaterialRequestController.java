package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPurchaseReceiptItemDto;
import com.motiveschina.erp.application.model.dto.MaterialTransferScheduleDto;
import com.motiveschina.erp.application.model.dto.ProductionMaterialRequestDto;
import com.motiveschina.erp.application.model.query.ProductionMaterialRequestQuery;
import com.motiveschina.erp.application.service.ProductionMaterialRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "生产物料需求管理", description = "生产物料需求的管理接口")
@RequiredArgsConstructor
public class ProductionMaterialRequestController {

    private final ProductionMaterialRequestService productionMaterialRequestService;

    @Operation(summary = "分页查询")
    @GetMapping("productionMaterialRequest.query")
    public PageResult<ProductionMaterialRequestDto> query(@ParameterObject ProductionMaterialRequestQuery query,
                                                          @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = productionMaterialRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "标记齐料状态")
    @PostMapping("productionMaterialRequest.markReady")
    public ProductionMaterialRequestDto markReady(
        @Parameter(description = "物料需求ID") @RequestParam Long id,
        @Parameter(description = "是否已齐料") @RequestParam Boolean isReady) {
        return productionMaterialRequestService.markReady(id, isReady);
    }

    @Operation(summary = "查询关联采购收货明细")
    @GetMapping("productionMaterialRequest.listReceiptItems")
    public List<MaterialPurchaseReceiptItemDto> listReceiptItems(
        @Parameter(description = "物料需求ID") @RequestParam Long id) {
        return productionMaterialRequestService.listReceiptItems(id);
    }

    @Operation(summary = "查询关联调拨计划")
    @GetMapping("productionMaterialRequest.listTransferSchedules")
    public List<MaterialTransferScheduleDto> listTransferSchedules(
        @Parameter(description = "物料需求ID") @RequestParam Long id) {
        return productionMaterialRequestService.listTransferSchedules(id);
    }
}