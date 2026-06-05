package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialPriceDto;
import com.motiveschina.erp.application.model.query.MaterialPriceQuery;
import com.motiveschina.erp.application.service.MaterialPriceService;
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
@Tag(name = "物料价格管理", description = "物料价格的管理接口")
@RequiredArgsConstructor
public class MaterialPriceController {

    private final MaterialPriceService materialPriceService;

    @Operation(summary = "保存草稿")
    @PostMapping("materialPrice.save")
    public MaterialPriceDto save(@Valid @RequestBody MaterialPriceDto dto) {
        return materialPriceService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialPrice.getById")
    public Optional<MaterialPriceDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("materialPrice.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialPriceService.delete(id);
    }

    @Operation(summary = "提交审批")
    @PostMapping("materialPrice.submit")
    public MaterialPriceDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.submit(id);
    }

    @Operation(summary = "审批同意")
    @PostMapping("materialPrice.approve")
    public MaterialPriceDto approve(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.approve(id);
    }

    @Operation(summary = "审批拒绝")
    @PostMapping("materialPrice.reject")
    public MaterialPriceDto reject(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.reject(id);
    }

    @Operation(summary = "重新提交")
    @PostMapping("materialPrice.resubmit")
    public MaterialPriceDto resubmit(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.resubmit(id);
    }

    @Operation(summary = "启用")
    @PostMapping("materialPrice.enable")
    public MaterialPriceDto enable(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.enable(id);
    }

    @Operation(summary = "禁用")
    @PostMapping("materialPrice.disable")
    public MaterialPriceDto disable(@Parameter(description = "ID") @RequestParam Long id) {
        return materialPriceService.disable(id);
    }

    @Operation(summary = "查询物料生效价格")
    @GetMapping("materialPrice.listEnabledByMaterial")
    public List<MaterialPriceDto> listEnabledByMaterial(
        @Parameter(description = "物料ID") @RequestParam Long materialId,
        @Parameter(description = "币种（可选）") @RequestParam(required = false) String currency
    ) {
        return materialPriceService.listEnabledByMaterial(materialId, currency);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialPrice.query")
    public PageResult<MaterialPriceDto> query(
        @ParameterObject MaterialPriceQuery query,
        @ParameterObject @PageableDefault(sort = {"id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialPriceService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}