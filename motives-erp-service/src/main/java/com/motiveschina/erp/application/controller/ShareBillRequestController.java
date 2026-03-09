package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.ShareBillRequestDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillDto;
import com.motiveschina.erp.application.model.dto.ShareLogisticsBillIDto;
import com.motiveschina.erp.application.model.query.ShareBillRequestQuery;
import com.motiveschina.erp.application.service.ShareBillRequestService;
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
@Tag(name = "共享账单", description = "共享账单管理接口")
@RequiredArgsConstructor
@Slf4j
public class ShareBillRequestController {

    private final ShareBillRequestService shareBillRequestService;

    @Operation(summary = "保存共享账单（仅主表）")
    @PostMapping("shareBillRequest.save")
    public ShareBillRequestDto save(@Validated @RequestBody ShareBillRequestDto dto) {
        return shareBillRequestService.save(dto);
    }

    @Operation(summary = "新增或修改账单明细")
    @PostMapping("shareBillRequest.saveLogisticsBill")
    public ShareBillRequestDto saveLogisticsBill(@Parameter(description = "共享账单ID") @RequestParam Long id,
                                                 @Validated @RequestBody ShareLogisticsBillDto dto) {
        return shareBillRequestService.saveLogisticsBill(id, dto);
    }

    @Operation(summary = "删除账单明细")
    @PostMapping("shareBillRequest.removeLogisticsBill")
    public ShareBillRequestDto removeLogisticsBill(@Parameter(description = "共享账单ID") @RequestParam Long id,
                                                   @Parameter(description = "明细ID") @RequestParam Long itemId) {
        return shareBillRequestService.removeLogisticsBill(id, itemId);
    }

    @Operation(summary = "删除共享账单")
    @PostMapping("shareBillRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        shareBillRequestService.delete(id);
    }

    @Operation(summary = "提交共享账单")
    @PostMapping("shareBillRequest.submit")
    public ShareBillRequestDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return shareBillRequestService.submit(id);
    }

    @Operation(summary = "提交单条账单明细")
    @PostMapping("shareBillRequest.submitLogisticsBill")
    public ShareBillRequestDto submitLogisticsBill(@Parameter(description = "共享账单ID") @RequestParam Long id,
                                                   @Parameter(description = "明细ID") @RequestParam Long itemId) {
        return shareBillRequestService.submitLogisticsBill(id, itemId);
    }

    @Operation(summary = "撤回单条账单明细")
    @PostMapping("shareBillRequest.revokeLogisticsBill")
    public ShareBillRequestDto revokeLogisticsBill(@Parameter(description = "共享账单ID") @RequestParam Long id,
                                                   @Parameter(description = "明细ID") @RequestParam Long itemId) {
        return shareBillRequestService.revokeLogisticsBill(id, itemId);
    }

    @Operation(summary = "导入账单明细Excel")
    @PostMapping("shareBillRequest.importLogisticsBills")
    public ShareLogisticsBillIDto importLogisticsBills(
        @Parameter(description = "共享账单ID") @RequestParam Long id,
        @Parameter(description = "Excel文件") @RequestParam("file") MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            return shareBillRequestService.importLogisticsBills(id, is, file.getOriginalFilename(), file.getSize());
        } catch (Exception e) {
            log.error("导入账单明细失败", e);
            return new ShareLogisticsBillIDto(false, "导入失败: " + e.getMessage(), 0, 0);
        }
    }
    @Operation(summary = "根据ID获取共享账单")
    @GetMapping("shareBillRequest.getById")
    public Optional<ShareBillRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return shareBillRequestService.getById(id);
    }

    @Operation(summary = "分页查询共享账单")
    @GetMapping("shareBillRequest.query")
    public PageResult<ShareBillRequestDto> query(@ParameterObject ShareBillRequestQuery query,
                                                 @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var result = shareBillRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }
}

