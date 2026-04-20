package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchasePositionDto;
import com.motiveschina.erp.application.model.query.PurchasePositionQuery;
import com.motiveschina.erp.application.service.PurchasePositionService;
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

/**
 * 采购岗位控制器。
 * 提供采购岗位的 CRUD 操作 API。
 */
@RestController
@Tag(name = "采购岗位", description = "采购岗位列表与 CRUD，用于用户采购职责分配")
@RequiredArgsConstructor
public class PurchasePositionController {

    private final PurchasePositionService purchasePositionService;

    @Operation(summary = "采购岗位列表")
    @GetMapping("purchasePosition.list")
    public List<PurchasePositionDto> list() {
        return purchasePositionService.list();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchasePosition.getById")
    public Optional<PurchasePositionDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchasePositionService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchasePosition.query")
    public PageResult<PurchasePositionDto> query(@ParameterObject PurchasePositionQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchasePositionService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("purchasePosition.save")
    public PurchasePositionDto save(@Valid @RequestBody PurchasePositionDto dto) {
        return purchasePositionService.save(dto);
    }

    @Operation(summary = "启用")
    @PostMapping("purchasePosition.enable")
    public PurchasePositionDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return purchasePositionService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("purchasePosition.disable")
    public PurchasePositionDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return purchasePositionService.disable(id);
    }

    @Operation(summary = "禁用并替换采购岗位")
    @PostMapping("purchasePosition.disableWithReplacement")
    public PurchasePositionDto disableWithReplacement(
            @Parameter(description = "要禁用的采购岗位ID") @RequestParam Long id,
            @Parameter(description = "替代采购岗位ID") @RequestParam Long replacementPositionId) {
        return purchasePositionService.disableWithReplacement(id, replacementPositionId);
    }

    @Operation(summary = "查询采购岗位关联物料数量")
    @GetMapping("purchasePosition.countMaterials")
    public long countMaterials(@Parameter(description = "采购岗位ID") @RequestParam Long purchasePositionId) {
        return purchasePositionService.countMaterialsByPurchasePositionId(purchasePositionId);
    }

    @Operation(summary = "删除")
    @PostMapping("purchasePosition.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchasePositionService.delete(id);
    }
}