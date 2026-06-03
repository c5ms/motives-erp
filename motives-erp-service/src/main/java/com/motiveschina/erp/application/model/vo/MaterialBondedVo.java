package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "保税物料简要信息")
public class MaterialBondedVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "电子手册编号")
    private String emlHeadNo;

    @Schema(description = "手册项号")
    private Integer emlImgNo;

    @Schema(description = "保税数量")
    private BigDecimal bondedQty;

    @Schema(description = "保税金额")
    private BigDecimal bondedAmount;
}