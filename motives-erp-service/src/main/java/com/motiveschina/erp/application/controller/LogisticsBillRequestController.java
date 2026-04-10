package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.LogisticsBillRequestDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemDto;
import com.motiveschina.erp.application.model.dto.LogisticsBillRequestItemIDto;
import com.motiveschina.erp.application.model.query.LogisticsBillRequestQuery;
import com.motiveschina.erp.application.service.LogisticsBillRequestService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Optional;

@RestController
@Tag(name = "物流账单", description = "物流账单管理接口")
@RequiredArgsConstructor
@Slf4j
public class LogisticsBillRequestController {

    private final LogisticsBillRequestService logisticsBillRequestService;

    @Operation(summary = "保存物流账单（仅主表）")
    @PostMapping("logisticsBillRequest.save")
    public LogisticsBillRequestDto save(@Validated @RequestBody LogisticsBillRequestDto dto) {
        return logisticsBillRequestService.save(dto);
    }

    @Operation(summary = "新增或修改账单明细")
    @PostMapping("logisticsBillRequest.saveLogisticsBill")
    public LogisticsBillRequestDto saveLogisticsBill(@Parameter(description = "物流账单ID") @RequestParam("id") Long id,
                                                    @Validated @RequestBody LogisticsBillRequestItemDto dto) {
        return logisticsBillRequestService.saveLogisticsBill(id, dto);
    }

    @Operation(summary = "删除账单明细")
    @PostMapping("logisticsBillRequest.removeLogisticsBill")
    public LogisticsBillRequestDto removeLogisticsBill(@Parameter(description = "物流账单ID") @RequestParam("id") Long id,
                                                      @Parameter(description = "明细ID") @RequestParam("itemId") Long itemId) {
        return logisticsBillRequestService.removeLogisticsBill(id, itemId);
    }

    @Operation(summary = "删除物流账单")
    @PostMapping("logisticsBillRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam("id") Long id) {
        logisticsBillRequestService.delete(id);
    }

    @Operation(summary = "提交物流账单")
    @PostMapping("logisticsBillRequest.submit")
    public LogisticsBillRequestDto submit(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return logisticsBillRequestService.submit(id);
    }

    @Operation(summary = "提交单条账单明细")
    @PostMapping("logisticsBillRequest.submitLogisticsBill")
    public LogisticsBillRequestDto submitLogisticsBill(@Parameter(description = "物流账单ID") @RequestParam("id") Long id,
                                                       @Parameter(description = "明细ID") @RequestParam("itemId") Long itemId) {
        return logisticsBillRequestService.submitLogisticsBill(id, itemId);
    }

    @Operation(summary = "撤回单条账单明细")
    @PostMapping("logisticsBillRequest.revokeLogisticsBill")
    public LogisticsBillRequestDto revokeLogisticsBill(@Parameter(description = "物流账单ID") @RequestParam("id") Long id,
                                                       @Parameter(description = "明细ID") @RequestParam("itemId") Long itemId) {
        return logisticsBillRequestService.revokeLogisticsBill(id, itemId);
    }

    @Operation(summary = "导入账单明细Excel")
    @PostMapping("logisticsBillRequest.importLogisticsBills")
    public LogisticsBillRequestItemIDto importLogisticsBills(
        @Parameter(description = "物流账单ID") @RequestParam("id") Long id,
        @Parameter(description = "Excel文件") @RequestParam("file") MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            return logisticsBillRequestService.importLogisticsBills(id, is, file.getOriginalFilename(), file.getSize());
        } catch (Exception e) {
            log.error("导入账单明细失败", e);
            return new LogisticsBillRequestItemIDto(false, "导入失败: " + e.getMessage(), 0, 0);
        }
    }

    @Operation(summary = "根据ID获取物流账单")
    @GetMapping("logisticsBillRequest.getById")
    public Optional<LogisticsBillRequestDto> getById(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return logisticsBillRequestService.getById(id);
    }

    @Operation(summary = "分页查询物流账单")
    @GetMapping("logisticsBillRequest.query")
    public PageResult<LogisticsBillRequestDto> query(@ParameterObject LogisticsBillRequestQuery query,
                                                     @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = logisticsBillRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "保存部门付款方绑定")
    @PostMapping("logisticsBillRequest.saveDeptCompany")
    public LogisticsBillRequestDto saveDeptCompany(
        @Parameter(description = "物流账单ID") @RequestParam Long id,
        @Parameter(description = "部门ID") @RequestParam Long deptId,
        @Parameter(description = "公司ID") @RequestParam(required = false) Long companyId) {
        return logisticsBillRequestService.saveDeptCompany(id, deptId, companyId);
    }
}
