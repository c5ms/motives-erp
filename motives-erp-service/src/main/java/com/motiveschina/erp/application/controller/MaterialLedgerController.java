package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialLedgerQuery;
import com.motiveschina.erp.application.service.MaterialLedgerService;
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

import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "物料台账管理")
@RequiredArgsConstructor
public class MaterialLedgerController {

    private final MaterialLedgerService service;

    @Operation(summary = "分页查询")
    @GetMapping("materialLedger.query")
    public PageResult<MaterialLedgerDto> query(
        @ParameterObject MaterialLedgerQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialLedger.getById")
    public Optional<MaterialLedgerDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "查询流水明细")
    @GetMapping("materialLedger.listTransactions")
    public List<MaterialLedgerTransactionDto> listTransactions(
        @Parameter(description = "台账ID") @RequestParam Long ledgerId) {
        return service.listTransactions(ledgerId);
    }
}