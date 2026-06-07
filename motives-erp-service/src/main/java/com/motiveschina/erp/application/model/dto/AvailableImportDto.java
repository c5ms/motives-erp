package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@Schema(description = "可复出口进口物料")
public class AvailableImportDto {

    @Schema(description = "进口物料ID")
    private Long materialImportId;

    @Schema(description = "进口单号")
    private String importOrderNo;

    @Schema(description = "物料编码")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "供应商简称")
    private String supplierShortName;

    @Schema(description = "进口数量")
    private BigDecimal importQty;

    @Schema(description = "已复出口数量")
    private BigDecimal reExportedQty;

    @Schema(description = "可复出口数量 = 进口数量 - 已复出口数量")
    private BigDecimal availableQty;
}
