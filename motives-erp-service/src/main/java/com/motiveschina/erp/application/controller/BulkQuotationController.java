package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.BulkQuotationDto;
import com.motiveschina.erp.application.model.query.BulkQuotationQuery;
import com.motiveschina.erp.application.service.BulkQuotationService;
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

import java.util.Optional;

@RestController
@Tag(name = "大货报价单管理", description = "大货报价单的管理接口")
@RequiredArgsConstructor
public class BulkQuotationController {

    private final BulkQuotationService bulkQuotationService;

    @Operation(summary = "保存")
    @PostMapping("bulkQuotation.save")
    public BulkQuotationDto save(@Valid @RequestBody BulkQuotationDto dto,
                                 @Parameter(description = "当前部门ID") @RequestParam(required = false) Long currentDeptId) {
        return bulkQuotationService.save(dto, currentDeptId);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("bulkQuotation.getById")
    public Optional<BulkQuotationDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkQuotationService.getById(id);
    }

    @Operation(summary = "删除")
    @PostMapping("bulkQuotation.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        bulkQuotationService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("bulkQuotation.submit")
    public BulkQuotationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkQuotationService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("bulkQuotation.revoke")
    public BulkQuotationDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return bulkQuotationService.revoke(id);
    }

    @Operation(summary = "搜索（选择器用，仅EFFECTIVE）")
    @GetMapping("bulkQuotation.search")
    public PageResult<BulkQuotationDto> search(@Parameter(description = "关键字(单号/单价)") @RequestParam(required = false) String keyword,
                                               @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
                                               @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkQuotationService.search(keyword, customerId, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "分页查询")
    @GetMapping("bulkQuotation.query")
    public PageResult<BulkQuotationDto> query(@ParameterObject BulkQuotationQuery query,
                                              @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = bulkQuotationService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}
