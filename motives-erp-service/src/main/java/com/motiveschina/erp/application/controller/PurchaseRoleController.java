package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseRoleDto;
import com.motiveschina.erp.application.model.query.PurchaseRoleQuery;
import com.motiveschina.erp.application.service.PurchaseRoleService;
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
@Tag(name = "采购角色", description = "采购角色列表与 CRUD，用于用户采购角色分配")
@RequiredArgsConstructor
public class PurchaseRoleController {

    private final PurchaseRoleService purchaseRoleService;

    @Operation(summary = "采购角色列表")
    @GetMapping("purchaseRole.list")
    public List<PurchaseRoleDto> list() {
        return purchaseRoleService.list();
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseRole.getById")
    public Optional<PurchaseRoleDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRoleService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseRole.query")
    public PageResult<PurchaseRoleDto> query(@ParameterObject PurchaseRoleQuery query,
                                             @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseRoleService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存")
    @PostMapping("purchaseRole.save")
    public PurchaseRoleDto save(@Valid @RequestBody PurchaseRoleDto dto) {
        return purchaseRoleService.save(dto);
    }

    @Operation(summary = "启用")
    @PostMapping("purchaseRole.enable")
    public PurchaseRoleDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRoleService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("purchaseRole.disable")
    public PurchaseRoleDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRoleService.disable(id);
    }

    @Operation(summary = "禁用并替换采购角色")
    @PostMapping("purchaseRole.disableWithReplacement")
    public PurchaseRoleDto disableWithReplacement(
            @Parameter(description = "要禁用的采购角色ID") @RequestParam Long id,
            @Parameter(description = "替代采购角色ID") @RequestParam Long replacementRoleId) {
        return purchaseRoleService.disableWithReplacement(id, replacementRoleId);
    }

    @Operation(summary = "查询采购角色关联物料数量")
    @GetMapping("purchaseRole.countMaterials")
    public long countMaterials(@Parameter(description = "采购角色ID") @RequestParam Long purchaseRoleId) {
        return purchaseRoleService.countMaterialsByPurchaseRoleId(purchaseRoleId);
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseRole.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseRoleService.delete(id);
    }
}
