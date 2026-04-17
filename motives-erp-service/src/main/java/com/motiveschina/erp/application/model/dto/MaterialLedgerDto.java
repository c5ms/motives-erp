package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import com.motiveschina.erp.domain.ledger.MaterialLedgerBizType;
import com.motiveschina.erp.domain.ledger.MaterialLedgerDirection;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "物料台账DTO")
public class MaterialLedgerDto {

    private Long id;

    private Long receiptItemId;
    private Long receiptId;
    private Long settlementId;
    private Long productionScheduleId;
    private Long materialId;
    private Long supplierId;
    private Long factoryId;
    private Long customerId;
    private Long styleId;
    private Long bulkOrderId;

    private Long buyerId;
    private Boolean isOverseas;

    private MaterialVo material;
    private SupplierVo supplier;
    private FactoryVo factory;
    private CustomerVo customer;
    private StyleVo style;
    private ProductionScheduleVo productionSchedule;
    private BulkOrderVo bulkOrder;
    private MaterialPurchaseContractVo contract;
    private CompanyVo buyer;

    private LocalDate businessDate;

    private BigDecimal settledUnitPrice;
    private BigDecimal invoiceUnitPrice;
    private String currency;
    private BigDecimal inQty;
    private BigDecimal inAmount;
    private BigDecimal outQty;
    private BigDecimal outAmount;
    private BigDecimal balanceQty;
    private BigDecimal balanceAmount;

    private BigDecimal invoicedAmount;
    private BigDecimal uninvoicedAmount;
    private String invoiceStatus;
    private List<String> invoiceNos;
}