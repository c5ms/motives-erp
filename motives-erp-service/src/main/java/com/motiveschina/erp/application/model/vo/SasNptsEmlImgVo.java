package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "电子手册料件信息")
public class SasNptsEmlImgVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "商品序号")
    private Integer gdsSeqNo;

    @Schema(description = "商品编码")
    private String gdeCd;

    @Schema(description = "商品名称")
    private String gdsNm;

    @Schema(description = "规格型号")
    private String endprdGdsSpcfModelDesc;

    @Schema(description = "申报计量单位")
    private String dclUnit;

    @Schema(description = "申报单价")
    private BigDecimal dclUprcAmt;

    @Schema(description = "申报币制")
    private String dclCurr;

    @Schema(description = "原产国")
    private String natcd;

    @Schema(description = "备案数量")
    private BigDecimal dclQty;

    @Schema(description = "已进口数量")
    private BigDecimal impQty;

    @Schema(description = "可进口数量")
    private BigDecimal theorRemainImpQty;
}