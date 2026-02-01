package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.MaterialDevApplyConverter;
import com.motiveschina.erp.application.model.dto.MaterialDevApplyDto;
import com.motiveschina.erp.application.model.query.MaterialDevApplyQuery;
import com.motiveschina.erp.application.service.MaterialDevApplyService;
import com.motiveschina.erp.domain.shared.no.No;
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

import java.util.Optional;

@RestController
@Tag(name = "物料开发申请", description = "物料开发申请（业务部门提交）")
@RequiredArgsConstructor
public class MaterialDevApplyController {

    private final MaterialDevApplyService materialDevApplyService;
    private final MaterialDevApplyConverter materialDevApplyConverter;

    @Operation(summary = "保存")
    @PostMapping("materialDevApply.save")
    public MaterialDevApplyDto save(@Validated @RequestBody MaterialDevApplyDto dto) {
        var apply = materialDevApplyService.save(dto);
        return materialDevApplyConverter.toDto(apply);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialDevApply.getById")
    public Optional<MaterialDevApplyDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return materialDevApplyConverter.toDto(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("materialDevApply.getByNo")
    public Optional<MaterialDevApplyDto> getByNo(@Parameter(description = "开发申请单号") @RequestParam No no) {
        return materialDevApplyConverter.toDtoByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("materialDevApply.query")
    public PageResult<MaterialDevApplyDto> query(@ParameterObject MaterialDevApplyQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = materialDevApplyService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements()).map(materialDevApplyConverter::toDto);
    }

    @Operation(summary = "删除")
    @PostMapping("materialDevApply.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        materialDevApplyService.delete(id);
    }

    @Operation(summary = "提交（生成开发需求，申请变为已提交）")
    @PostMapping("materialDevApply.submit")
    public MaterialDevApplyDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        var apply = materialDevApplyService.submit(id);
        return materialDevApplyConverter.toDto(apply);
    }

    @Operation(summary = "撤销提交（回退为草稿，删除关联开发需求）")
    @PostMapping("materialDevApply.revoke")
    public MaterialDevApplyDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        var apply = materialDevApplyService.revoke(id);
        return materialDevApplyConverter.toDto(apply);
    }
}
