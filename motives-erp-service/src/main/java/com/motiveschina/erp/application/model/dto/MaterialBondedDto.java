package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "保税物料")
public class MaterialBondedDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "物料进口ID")
    private Long materialImportId;

    @Schema(description = "电子手册ID")
    private Long emlHeadId;

    @Schema(description = "手册项号")
    private Integer emlImgNo;

    @Schema(description = "保税数量")
    private BigDecimal bondedQty;

    @Schema(description = "保税金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal bondedAmount;
}