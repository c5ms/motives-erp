package com.motiveschina.erp.application.model.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TariffSettlementFeeDto {

    private Long id;
    private Long version;

    private Long tariffSettlementId;

    private Long shipmentId;
    private String shipmentNo;

    private String feeType;
    private BigDecimal amount;
    private String remark;
}