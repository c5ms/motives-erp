package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseSampleApplicationDto;
import com.motiveschina.erp.application.model.dto.PurchaseSampleDetailDto;
import com.motiveschina.erp.application.model.query.PurchaseSampleApplicationQuery;
import com.motiveschina.erp.application.service.PurchaseSampleApplicationService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "采购调放样申请管理")
@RequiredArgsConstructor
public class PurchaseSampleApplicationController {

    private final PurchaseSampleApplicationService service;

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSampleApplication.query")
    public PageResult<PurchaseSampleApplicationDto> query(
        @ParameterObject PurchaseSampleApplicationQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "获取详情")
    @GetMapping("purchaseSampleApplication.getById")
    public Optional<PurchaseSampleApplicationDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "创建申请")
    @PostMapping("purchaseSampleApplication.create")
    public PurchaseSampleApplicationDto create(@Valid @RequestBody PurchaseSampleApplicationDto dto) {
        return service.create(dto);
    }

    @Operation(summary = "保存申请")
    @PostMapping("purchaseSampleApplication.save")
    public PurchaseSampleApplicationDto save(@Valid @RequestBody PurchaseSampleApplicationDto dto) {
        return service.save(dto);
    }

    @Operation(summary = "提交审批")
    @PostMapping("purchaseSampleApplication.submit")
    public PurchaseSampleApplicationDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return service.submit(id);
    }

    @Operation(summary = "审批通过")
    @PostMapping("purchaseSampleApplication.approve")
    public PurchaseSampleApplicationDto approve(@Parameter(description = "ID") @RequestParam Long id) {
        return service.approve(id);
    }

    @Operation(summary = "审批拒绝")
    @PostMapping("purchaseSampleApplication.reject")
    public PurchaseSampleApplicationDto reject(@Parameter(description = "ID") @RequestParam Long id) {
        return service.reject(id);
    }

    @Operation(summary = "撤回申请")
    @PostMapping("purchaseSampleApplication.revoke")
    public PurchaseSampleApplicationDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return service.revoke(id);
    }

    @Operation(summary = "采购确认")
    @PostMapping("purchaseSampleApplication.purchaseConfirm")
    public PurchaseSampleApplicationDto purchaseConfirm(@Parameter(description = "ID") @RequestParam Long id) {
        return service.purchaseConfirm(id);
    }

    @Operation(summary = "删除申请")
    @PostMapping("purchaseSampleApplication.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        service.delete(id);
    }

    @Operation(summary = "保存样料明细")
    @PostMapping("purchaseSampleApplication.saveDetails")
    public List<PurchaseSampleDetailDto> saveDetails(
        @Parameter(description = "申请单ID") @RequestParam Long applicationId,
        @Valid @RequestBody List<PurchaseSampleDetailDto> details) {
        return service.saveDetails(applicationId, details);
    }

    @Operation(summary = "删除样料明细")
    @PostMapping("purchaseSampleApplication.deleteDetails")
    public void deleteDetails(
        @Parameter(description = "申请单ID") @RequestParam Long applicationId,
        @RequestBody List<Long> detailIds) {
        service.deleteDetails(applicationId, detailIds);
    }
}