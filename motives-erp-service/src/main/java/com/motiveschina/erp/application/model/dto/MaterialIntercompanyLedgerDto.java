package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "跨公司物料台账DTO")
public class MaterialIntercompanyLedgerDto {

    private Long id;

    private Long materialId;
    private Long supplierId;
    private Long factoryId;
    private Long customerId;
    private Long styleId;
    private Long bulkOrderId;
    private Long contractId;
    private Long sellerId;
    private Long buyerId;
    private Long receiptItemId;

    private MaterialVo material;
    private SupplierVo supplier;
    private FactoryVo factory;
    private CustomerVo customer;
    private StyleVo style;
    private BulkOrderVo bulkOrder;
    private MaterialPurchaseContractVo contract;
    private CompanyVo seller;
    private CompanyVo buyer;

    private LocalDate transferDate;
    private LocalDate businessDate;

    private String currency;

    private BigDecimal inQty;
    private BigDecimal inOriginalAmount;
    private BigDecimal inMarkupAmount;
    private BigDecimal inTotalAmount;

    private BigDecimal outQty;
    private BigDecimal outOriginalAmount;
    private BigDecimal outMarkupAmount;
    private BigDecimal outTotalAmount;

    private BigDecimal balanceQty;
    private BigDecimal balanceOriginalAmount;
    private BigDecimal balanceMarkupAmount;
    private BigDecimal balanceTotalAmount;

    private List<MaterialIntercompanyLedgerTransactionDto> transactions;
}