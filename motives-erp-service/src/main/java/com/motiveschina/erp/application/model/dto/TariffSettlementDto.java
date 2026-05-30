package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.actions.TariffSettlementAction;
import com.motiveschina.erp.domain.financial.tariff.TariffSettlementStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TariffSettlementDto {

    private Long id;
    private Long version;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    private Long createBy;
    private String creator;
    private String department;

    private String no;

    private Long customerId;
    private String customerName;
    private String customerShortName;

    private String currency;

    private Long companyId;
    private String companyName;
    private String companyShortName;

    private Long payeeId;
    private String payeeName;
    private String payeeShortName;
    private String payeeBank;
    private String payeeBankAccount;
    private String payeeSwiftCode;

    private TariffSettlementStatus status;

    private LocalDate settlementDate;
    private String settler;

    private Integer shipmentCount;
    private BigDecimal totalAmount;
    private BigDecimal totalFeeAmount;

    private String remark;

    private List<TariffSettlementFeeDto> fees;

    private List<BulkShipmentDto> shipments;

    private Long paymentRequestId;
    private String paymentRequestNo;
    private Boolean isPaid;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY, value = "$action")
    private TariffSettlementAction action;
}