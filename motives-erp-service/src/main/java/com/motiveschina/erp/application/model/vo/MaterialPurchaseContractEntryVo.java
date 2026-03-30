package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "采购合同条目简单信息")
public class MaterialPurchaseContractEntryVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "采购合同 ID")
    private Long purchaseContractId;

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "供应商 ID")
    private Long supplierId;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQty = BigDecimal.ZERO;

    @Schema(description = "已结算数量")
    private BigDecimal settledQty = BigDecimal.ZERO;

    @Schema(description = "未结算数量")
    private BigDecimal unSettledQty;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "含税总金额")
    private BigDecimal totalAmountWithTax;

    @Schema(description = "到料日期")
    private LocalDate deliveryDate;
}
