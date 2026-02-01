package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialDevRequestConverter;
import com.motiveschina.erp.application.model.dto.MaterialDevRequestDto;
import com.motiveschina.erp.application.model.query.MaterialDevRequestQuery;
import com.motiveschina.erp.application.service.MaterialDevRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@Tag(name = "物料开发需求", description = "物料开发需求（采购部门执行）")
@RequiredArgsConstructor
public class MaterialDevRequestController {

    private final MaterialDevRequestService materialDevRequestService;
    private final MaterialDevRequestConverter materialDevRequestConverter;

    @Operation(summary = "根据ID获取")
    @GetMapping("materialDevRequest.getById")
    public Optional<MaterialDevRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevRequestConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialDevRequest.query")
    public PageResult<MaterialDevRequestDto> query(@ParameterObject MaterialDevRequestQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialDevRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialDevRequestConverter::toDto);
    }

    @Operation(summary = "开始开发（申请同步为开发中）")
    @PostMapping("materialDevRequest.startDevelop")
    public MaterialDevRequestDto startDevelop(@Parameter(description = "开发需求ID") @RequestParam Long id) {
        var request = materialDevRequestService.startDevelop(id);
        return materialDevRequestConverter.toDto(request);
    }

    @Operation(summary = "取消开发（需求回退为待开发，申请回退为已提交）")
    @PostMapping("materialDevRequest.cancelDevelop")
    public MaterialDevRequestDto cancelDevelop(@Parameter(description = "开发需求ID") @RequestParam Long id) {
        var request = materialDevRequestService.cancelDevelop(id);
        return materialDevRequestConverter.toDto(request);
    }

    @Operation(summary = "完成开发（登记完成物料，申请同步为完成）")
    @PostMapping("materialDevRequest.complete")
    public MaterialDevRequestDto complete(@Parameter(description = "开发需求ID") @RequestParam Long id,
                                         @Parameter(description = "完成物料档案ID") @RequestParam Long completedMaterialId) {
        var request = materialDevRequestService.complete(id, completedMaterialId);
        return materialDevRequestConverter.toDto(request);
    }

    @Operation(summary = "撤销完成（回退为开发中，申请同步为开发中）")
    @PostMapping("materialDevRequest.revoke")
    public MaterialDevRequestDto revoke(@Parameter(description = "开发需求ID") @RequestParam Long id) {
        var request = materialDevRequestService.revoke(id);
        return materialDevRequestConverter.toDto(request);
    }
}
