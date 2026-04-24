package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购收料单条目简单信息")
public class MaterialPurchaseReceiptItemVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "收料单ID")
    private Long receiptId;

    @Schema(description = "收料单编号")
    private String receiptNo;

    @Schema(description = "合同条目ID")
    private Long contractEntryId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商信息")
    private SupplierVo supplier;

    @Schema(description = "预计数量（供应商出厂数量）")
    private BigDecimal expectedQty;

    @Schema(description = "实收数量（工厂实际收到数量）")
    private BigDecimal receiveQty;

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "结算数量")
    private BigDecimal settledQty;

    @Schema(description = "结算单价")
    private BigDecimal settledUnitPrice;

@Schema(description = "结算金额")
    private BigDecimal settledAmount;

    @Schema(description = "开票单价")
    private BigDecimal invoiceUnitPrice;

    }