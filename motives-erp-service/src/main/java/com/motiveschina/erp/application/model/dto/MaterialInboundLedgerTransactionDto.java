package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.financial.material.MaterialInboundBizType;
import com.motiveschina.erp.domain.financial.material.MaterialLedgerDirection;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "出入库流水DTO")
public class MaterialInboundLedgerTransactionDto {

    private Long id;
    private Long ledgerId;
    private MaterialInboundBizType bizType;
    private MaterialLedgerDirection direction;
    private BigDecimal changeQty;
    private BigDecimal amount;
    private LocalDate businessDate;
    private LocalDateTime transactionTime;

    private Long materialBatchId;
    private Long shipmentMaterialCostId;
}
