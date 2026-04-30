package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialIntercompanyLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialIntercompanyLedgerQuery;
import com.motiveschina.erp.application.service.MaterialIntercompanyLedgerService;
import com.motiveschina.erp.framework.core.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "跨公司物料台账管理")
@RequiredArgsConstructor
public class MaterialIntercompanyLedgerController {

    private final MaterialIntercompanyLedgerService service;

    @Operation(summary = "分页查询")
    @GetMapping("materialIntercompanyLedger.query")
    public PageResult<MaterialIntercompanyLedgerDto> query(
        @ParameterObject MaterialIntercompanyLedgerQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var page = service.query(query, pageable);
        return PageResult.of(page.getContent(), page.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialIntercompanyLedger.getById")
    public Optional<MaterialIntercompanyLedgerDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "查询流水明细")
    @GetMapping("materialIntercompanyLedger.listTransactions")
    public List<MaterialIntercompanyLedgerTransactionDto> listTransactions(
        @Parameter(description = "台账ID") @RequestParam Long ledgerId) {
        return service.listTransactions(ledgerId);
    }
}