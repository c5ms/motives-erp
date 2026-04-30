package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerDto;
import com.motiveschina.erp.application.model.dto.MaterialInboundLedgerTransactionDto;
import com.motiveschina.erp.application.model.query.MaterialInboundLedgerQuery;
import com.motiveschina.erp.application.service.MaterialInboundLedgerService;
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
public class MaterialInboundLedgerController {

    private final MaterialInboundLedgerService service;

    @Operation(summary = "分页查询")
    @GetMapping("materialInboundLedger.query")
    public PageResult<MaterialInboundLedgerDto> query(
        @ParameterObject MaterialInboundLedgerQuery query,
        @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = service.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements());
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("materialInboundLedger.getById")
    public Optional<MaterialInboundLedgerDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return service.getById(id);
    }

    @Operation(summary = "查询流水明细")
    @GetMapping("materialInboundLedger.listTransactions")
    public List<MaterialInboundLedgerTransactionDto> listTransactions(
        @Parameter(description = "台账ID") @RequestParam Long ledgerId) {
        return service.listTransactions(ledgerId);
    }
}
