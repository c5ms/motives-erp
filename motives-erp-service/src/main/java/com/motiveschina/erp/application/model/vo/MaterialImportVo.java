package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料进口简要信息")
public class MaterialImportVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商简称")
    private String supplierShortName;

    @Schema(description = "进口数量")
    private BigDecimal importQty;

    @Schema(description = "合同单价")
    private BigDecimal contractUnitPrice;

    @Schema(description = "报关单价")
    private BigDecimal customsUnitPrice;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "税金")
    private BigDecimal tariffAmount;
}