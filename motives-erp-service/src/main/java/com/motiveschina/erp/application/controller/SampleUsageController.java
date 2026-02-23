package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.SampleUsageDto;
import com.motiveschina.erp.application.model.query.SampleUsageQuery;
import com.motiveschina.erp.application.model.vo.SampleUsageInventoryVo;
import com.motiveschina.erp.application.service.SampleUsageService;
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

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "样衣领用", description = "样衣领用单管理接口")
@RequiredArgsConstructor
public class SampleUsageController {

    private final SampleUsageService sampleUsageService;

    @Operation(summary = "保存")
    @PostMapping("sampleUsage.save")
    public SampleUsageDto save(@Validated @RequestBody SampleUsageDto dto) {
        return sampleUsageService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("sampleUsage.getById")
    public Optional<SampleUsageDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleUsageService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("sampleUsage.query")
    public PageResult<SampleUsageDto> query(@ParameterObject SampleUsageQuery query,
                                            @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = sampleUsageService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "提交")
    @PostMapping("sampleUsage.submit")
    public SampleUsageDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleUsageService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("sampleUsage.revoke")
    public SampleUsageDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return sampleUsageService.revoke(id);
    }

    @Operation(summary = "删除")
    @PostMapping("sampleUsage.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        sampleUsageService.delete(id);
    }

    @Operation(summary = "可用样衣库存（供领用选择）")
    @GetMapping("sampleUsage.listAvailableInventory")
    public List<SampleUsageInventoryVo> listAvailableInventory(
        @Parameter(description = "客户ID") @RequestParam Long customerId,
        @Parameter(description = "款式ID") @RequestParam(required = false) Long styleId) {
        return sampleUsageService.listAvailableInventory(customerId, styleId);
    }
}
