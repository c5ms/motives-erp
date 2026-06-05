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

    @Schema(description = "手册编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String emlNo;

    @Schema(description = "料件名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String gdsNm;

    @Schema(description = "商品编码", accessMode = Schema.AccessMode.READ_ONLY)
    private String gdeCd;

    @Schema(description = "申报数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal dclQty;

    @Schema(description = "已进口数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal impQty;

    @Schema(description = "已出口数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal expConsumeQty;

    @Schema(description = "可进口数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal theorRemainImpQty;
}