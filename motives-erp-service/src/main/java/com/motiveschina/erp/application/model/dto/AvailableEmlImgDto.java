package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "可用手册料件")
public class AvailableEmlImgDto {

    @Schema(description = "电子手册ID")
    private Long emlHeadId;

    @Schema(description = "手册编号")
    private String emlNo;

    @Schema(description = "经营企业名称")
    private String bizopEtpsNm;

    @Schema(description = "商品序号（手册项号）")
    private Integer gdsSeqNo;

    @Schema(description = "料号")
    private String gdsMtno;

    @Schema(description = "商品编码")
    private String gdeCd;

    @Schema(description = "商品名称")
    private String gdsNm;

    @Schema(description = "申报数量")
    private BigDecimal dclQty;

    @Schema(description = "已进口数量")
    private BigDecimal impQty;

    @Schema(description = "已出口数量")
    private BigDecimal expConsumeQty;

    @Schema(description = "可进口数量")
    private BigDecimal theorRemainImpQty;

    @Schema(description = "规格型号")
    private String endprdGdsSpcfModelDesc;
}
