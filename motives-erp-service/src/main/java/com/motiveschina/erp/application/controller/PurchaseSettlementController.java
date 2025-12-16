package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.converter.PurchaseSettlementConverter;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.dto.PurchaseSettlementItemDto;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.PurchaseSettlementService;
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
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@Tag(name = "采购结算管理", description = "采购结算的管理接口")
@RequiredArgsConstructor
public class PurchaseSettlementController {

    private final PurchaseSettlementService purchaseSettlementService;
    private final PurchaseSettlementConverter purchaseSettlementConverter;


    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseSettlement.getById")
    public Optional<PurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        return purchaseSettlementConverter.toDto(id);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSettlement.query")
    public PageResult<PurchaseSettlementDto> query(@ParameterObject PurchaseSettlementQuery query,
                                                   @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseSettlementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(purchaseSettlementConverter::toDto);
    }

    @Operation(summary = "查询结算项明细列表")
    @GetMapping("purchaseSettlement.items")
    public List<PurchaseSettlementItemDto> items(@Parameter(description = "结算ID") @RequestParam Long settlementId) {
        return purchaseSettlementService.items(settlementId)
            .map(purchaseSettlementConverter::toItemDtos)
            .orElse(Collections.emptyList());
    }
}

