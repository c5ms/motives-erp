package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.material.MaterialIntercompanyBizType;
import com.motiveschina.erp.domain.financial.material.MaterialLedgerDirection;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "跨公司物料台账流水DTO")
public class MaterialIntercompanyLedgerTransactionDto {

    private Long id;
    private Long ledgerId;

    private MaterialLedgerDirection direction;
    private MaterialIntercompanyBizType bizType;

    private BigDecimal qty;
    private BigDecimal originalAmount;
    private BigDecimal markupAmount;
    private BigDecimal totalAmount;

    private LocalDate businessDate;
    private LocalDateTime transactionTime;

    private Long targetCompanyId;
    private Long deliveryRequestId;
    private Long materialShipmentId;
}