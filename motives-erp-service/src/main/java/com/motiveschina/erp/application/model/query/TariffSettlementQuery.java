package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.financial.tariff.TariffSettlementStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TariffSettlementQuery {

    private String keyword;

    private TariffSettlementStatus status;

    private Long customerId;

    private String no;

    private LocalDate createAtStart;
    private LocalDate createAtEnd;

    private LocalDate settlementDateStart;
    private LocalDate settlementDateEnd;
}