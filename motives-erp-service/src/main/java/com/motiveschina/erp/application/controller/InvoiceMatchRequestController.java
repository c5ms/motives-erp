package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.InvoiceMatchRequestDto;
import com.motiveschina.erp.application.model.query.InvoiceMatchRequestQuery;
import com.motiveschina.erp.application.service.InvoiceMatchRequestService;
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
@Tag(name = "发票登记", description = "发票与收料匹配登记")
@RequiredArgsConstructor
public class InvoiceMatchRequestController {

    private final InvoiceMatchRequestService invoiceMatchRequestService;

    @Operation(summary = "保存")
    @PostMapping("invoiceMatchRequest.save")
    public InvoiceMatchRequestDto save(@Validated @RequestBody InvoiceMatchRequestDto dto) {
        return invoiceMatchRequestService.save(dto);
    }

    @Operation(summary = "提交")
    @PostMapping("invoiceMatchRequest.submit")
    public InvoiceMatchRequestDto submit(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.submit(id);
    }

    @Operation(summary = "删除")
    @PostMapping("invoiceMatchRequest.delete")
    public void delete(@Parameter(description = "ID") @RequestParam("id") Long id) {
        invoiceMatchRequestService.delete(id);
    }

    @Operation(summary = "根据 ID 获取")
    @GetMapping("invoiceMatchRequest.getById")
    public Optional<InvoiceMatchRequestDto> getById(@Parameter(description = "ID") @RequestParam("id") Long id) {
        return invoiceMatchRequestService.getById(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("invoiceMatchRequest.query")
    public PageResult<InvoiceMatchRequestDto> query(@ParameterObject InvoiceMatchRequestQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invoiceMatchRequestService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }
}
