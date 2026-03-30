package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.InvoiceDto;
import com.motiveschina.erp.application.model.query.InvoiceQuery;
import com.motiveschina.erp.application.service.InvoiceService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@RestController
@Tag(name = "发票单据", description = "财务发票单据管理接口")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @Operation(summary = "分页查询")
    @GetMapping("invoice.query")
    public PageResult<InvoiceDto> query(@ParameterObject InvoiceQuery query,
                                        @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invoiceService.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "发票登记-分页查询可选发票")
    @GetMapping("invoice.queryForInvoiceMatchRequest")
    public PageResult<InvoiceDto> queryForInvoiceMatchRequest(@ParameterObject InvoiceQuery query,
                                                              @ParameterObject @PageableDefault(sort = "id", size = 20, direction = Sort.Direction.DESC) Pageable pageable) {
        var page = invoiceService.queryForInvoiceMatchRequest(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("invoice.getById")
    public Optional<InvoiceDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return invoiceService.getById(id);
    }

    @Operation(summary = "保存")
    @PostMapping("invoice.save")
    public InvoiceDto save(@RequestBody InvoiceDto dto) {
        return invoiceService.save(dto);
    }

    @Operation(summary = "删除")
    @PostMapping("invoice.delete")
    public void delete(@Parameter(description = "ID") @RequestParam Long id) {
        invoiceService.delete(id);
    }

    @Operation(summary = "提交（草稿→已提交）")
    @PostMapping("invoice.submit")
    public InvoiceDto submit(@Parameter(description = "ID") @RequestParam Long id) {
        return invoiceService.submit(id);
    }

    @Operation(summary = "取消（已提交→已取消）")
    @PostMapping("invoice.cancelInvoice")
    public InvoiceDto cancelInvoice(@Parameter(description = "ID") @RequestParam Long id) {
        return invoiceService.cancelInvoice(id);
    }

    @Operation(summary = "上传PDF并导入生成发票")
    @PostMapping(value = "invoice.importPdf", consumes = {"multipart/form-data"})
    public InvoiceDto importPdf(@Parameter(description = "PDF文件") @RequestPart("file") MultipartFile file) throws Exception {
        try (var in = file.getInputStream()) {
            return invoiceService.importPdf(in, file.getOriginalFilename());
        }
    }
}

