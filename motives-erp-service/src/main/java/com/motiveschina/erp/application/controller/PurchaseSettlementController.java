package com.motiveschina.erp.application.controller;

import com.motiveschina.erp.application.model.dto.PurchaseSettlementDto;
import com.motiveschina.erp.application.model.query.PurchaseSettlementQuery;
import com.motiveschina.erp.application.service.PurchaseSettlementService;
import com.motiveschina.erp.domain.financial.Settlement;
import com.motiveschina.erp.domain.financial.SettlementRepository;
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
@Tag(name = "采购结算管理", description = "采购结算的管理接口")
@RequiredArgsConstructor
public class PurchaseSettlementController {

    private final PurchaseSettlementService purchaseSettlementService;
    private final SettlementRepository settlementRepository;

    @Operation(summary = "保存")
    @PostMapping("purchaseSettlement.save")
    public PurchaseSettlementDto save(@Validated @RequestBody PurchaseSettlementDto dto) {
        var settlement = purchaseSettlementService.save(dto);
        return toDto(settlement);
    }

    @Operation(summary = "根据ID获取")
    @GetMapping("purchaseSettlement.getById")
    public Optional<PurchaseSettlementDto> getById(@Parameter(description = "ID") @RequestParam Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return settlementRepository.findById(id).map(this::toDto);
    }

    @Operation(summary = "分页查询")
    @GetMapping("purchaseSettlement.query")
    public PageResult<PurchaseSettlementDto> query(@ParameterObject PurchaseSettlementQuery query,
                                                    @ParameterObject @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        var result = purchaseSettlementService.query(query, pageable);
        return PageResult.of(result.getContent(), result.getTotalElements())
            .map(this::toDto);
    }

    private PurchaseSettlementDto toDto(Settlement settlement) {
        if (settlement == null) {
            return null;
        }
        return PurchaseSettlementDto.builder()
            .id(settlement.getId())
            .version(settlement.getVersion())
            .purchaseOrderId(settlement.getPurchaseOrderId())
            .purchaseOrderNo(settlement.getPurchaseOrderNo())
            .purchaseContractNo(settlement.getPurchaseContractNo())
            .productionOrderId(settlement.getProductionOrderId())
            .deliveryOrderId(settlement.getDeliveryOrderId())
            .type(settlement.getType())
            .contractAmount(settlement.getContractAmount())
            .totalAmount(settlement.getTotalAmount())
            .deductionAmount(settlement.getDeductionAmount())
            .additionAmount(settlement.getAdditionAmount())
            .payableAmount(settlement.getPayableAmount())
            .paidAmount(settlement.getPaidAmount())
            .unpaidAmount(settlement.getUnpaidAmount())
            .pendingAmount(settlement.getPendingAmount())
            .status(settlement.getStatus())
            .currency(settlement.getCurrency())
            .paymentMethod(settlement.getPaymentMethod())
            .createAt(settlement.getCreateAt())
            .updateAt(settlement.getUpdateAt())
            .build();
    }
}

