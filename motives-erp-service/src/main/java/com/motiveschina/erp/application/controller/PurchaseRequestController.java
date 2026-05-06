package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseRequestDto;
import com.motiveschina.erp.application.model.dto.PurchaseRequestItemDto;
import com.motiveschina.erp.application.model.query.PurchaseRequestQuery;
import com.motiveschina.erp.application.service.PurchaseRequestService;
import com.motiveschina.erp.domain.core.no.OrderNo;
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
@Tag(name = "物料采购申请单管理")
@RequiredArgsConstructor
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;

    @Operation(summary = "保存")
    @PostMapping("purchaseRequest.save")
    public PurchaseRequestDto save(@Validated @RequestBody PurchaseRequestDto dto) {
        return purchaseRequestService.save(dto);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseRequest.getById")
    public Optional<PurchaseRequestDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRequestService.getById(id);
    }

    @Operation(summary = "根据单号获取")
    @GetMapping("purchaseRequest.getByNo")
    public Optional<PurchaseRequestDto> getByNo(@Parameter(description = "采购单号") @RequestParam OrderNo no) {
        return purchaseRequestService.getByNo(no);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseRequest.query")
    public PageResult<PurchaseRequestDto> query(@ParameterObject PurchaseRequestQuery query,
                                                      @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseRequestService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "删除")
    @PostMapping("purchaseRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        purchaseRequestService.delete(id);
    }

    @Operation(summary = "提交")
    @PostMapping("purchaseRequest.submit")
    public PurchaseRequestDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRequestService.submit(id);
    }

    @Operation(summary = "撤销")
    @PostMapping("purchaseRequest.revoke")
    public PurchaseRequestDto revoke(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseRequestService.revoke(id);
    }

    @Operation(summary = "保存明细")
    @PostMapping("purchaseRequest.saveItem")
    public PurchaseRequestItemDto saveItem(@Parameter(description = "采购单ID") @RequestParam Long requestId,
                                                 @Validated @RequestBody PurchaseRequestItemDto itemDto) {
        return purchaseRequestService.saveItem(requestId, itemDto);
    }

    @Operation(summary = "删除明细")
    @PostMapping("purchaseRequest.deleteItem")
    public void deleteItem(@Parameter(description = "采购单ID") @RequestParam Long requestId,
                           @Parameter(description = "明细ID") @RequestParam Long itemId) {
        purchaseRequestService.deleteItem(requestId, itemId);
    }
}
