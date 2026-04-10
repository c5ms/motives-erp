package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialTestRequestDto;
import com.motiveschina.erp.application.model.query.MaterialTestRequestQuery;
import com.motiveschina.erp.application.service.MaterialTestRequestService;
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
import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@Tag(name = "物料测试申请管理", description = "物料测试申请的管理接口")
public class MaterialTestRequestController {

    private final MaterialTestRequestService service;

    @Operation(summary = "分页查询")
    @GetMapping("MaterialTestRequest.query")
    public PageResult<MaterialTestRequestDto> query(@ParameterObject MaterialTestRequestQuery query, @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "搜索")
    @GetMapping("MaterialTestRequest.search")
    public PageResult<MaterialTestRequestDto> search(@Parameter(description = "搜索关键词") @RequestParam String keyword, @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.search(keyword, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "按ID查询")
    @GetMapping("MaterialTestRequest.getById")
    public Optional<MaterialTestRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "保存")
    @PostMapping("MaterialTestRequest.save")
    public MaterialTestRequestDto save(@Valid @RequestBody MaterialTestRequestDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("MaterialTestRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("MaterialTestRequest.submit")
    public MaterialTestRequestDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "开始测试")
    @PostMapping("MaterialTestRequest.start")
    public MaterialTestRequestDto start(@Parameter(description = "ID") @RequestParam Long id) {
        return service.start(id);
    }

    @Operation(summary = "完成测试")
    @PostMapping("MaterialTestRequest.complete")
    public MaterialTestRequestDto complete(@Parameter(description = "ID") @RequestParam Long id, @Parameter(description = "报告号") @RequestParam String reportNo, @Parameter(description = "报告日期") @RequestParam LocalDate reportDate) {
        return service.complete(id, reportNo, reportDate);
    }

    @Operation(summary = "结算")
    @PostMapping("MaterialTestRequest.settle")
    public MaterialTestRequestDto settle(@Parameter(description = "ID") @RequestParam Long id, @Parameter(description = "结算金额") @RequestParam BigDecimal settlementAmount) {
        return service.settle(id, settlementAmount);
    }

    @Operation(summary = "撤销")
    @PostMapping("MaterialTestRequest.revoke")
    public MaterialTestRequestDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }
}
