package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerDirection;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "出入库流水DTO")
public class MaterialLedgerTransactionDto {

    private Long id;
    private Long ledgerId;
    private MaterialLedgerBizType bizType;
    private MaterialLedgerDirection direction;
    private BigDecimal changeQty;
    private BigDecimal amount;
    private LocalDate businessDate;
    private LocalDateTime transactionTime;

    private Long receiptItemId;
    private Long shipmentMaterialCostId;
}