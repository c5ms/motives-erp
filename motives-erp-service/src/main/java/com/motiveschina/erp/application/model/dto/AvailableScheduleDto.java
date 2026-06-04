package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "可出货采购计划")
public class AvailableScheduleDto {

    @Schema(description = "采购计划ID")
    private Long scheduleId;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商简称")
    private String supplierShortName;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "款式名称")
    private String styleName;

    @Schema(description = "订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "工厂名称")
    private String factoryName;

    @Schema(description = "采购数量")
    private BigDecimal purchaseQuantity;

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "采购合同明细ID")
    private Long purchaseOrderEntryId;

    @Schema(description = "采购币种")
    private String currency;

}