package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "核注清单表体项")
public class InvtListTypeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "商品序号")
    private Integer gdsSeqNo;

    @Schema(description = "备案序号")
    private Integer putrecSeqNo;

    @Schema(description = "商品料号")
    private String gdsMtno;

    @Schema(description = "商品编码")
    private String gdeCd;

    @Schema(description = "商品名称")
    private String gdsNm;

    @Schema(description = "商品规格型号")
    private String gdsSpcfModelDesc;

    @Schema(description = "申报计量单位")
    private String dclUnit;

    @Schema(description = "法定计量单位")
    private String lawfUnit;

    @Schema(description = "法定第二计量单位")
    private String secdLawfUnit;

    @Schema(description = "原产国(地区)")
    private String nat;

    @Schema(description = "企业申报单价")
    private BigDecimal dclUprcAmt;

    @Schema(description = "企业申报总价")
    private BigDecimal dclTotalAmt;

    @Schema(description = "美元统计总金额")
    private BigDecimal usdStatTotalAmt;

    @Schema(description = "币制")
    private String dclCurr;

    @Schema(description = "法定数量")
    private BigDecimal lawfQty;

    @Schema(description = "第二法定数量")
    private BigDecimal secdLawfQty;

    @Schema(description = "重量比例因子")
    private BigDecimal wtSfVal;

    @Schema(description = "第一比例因子")
    private BigDecimal fstSfVal;

    @Schema(description = "第二比例因子")
    private BigDecimal secdSfVal;

    @Schema(description = "申报数量")
    private BigDecimal dclQty;

    @Schema(description = "毛重")
    private BigDecimal grossWt;

    @Schema(description = "净重")
    private BigDecimal netWt;

    @Schema(description = "征免方式")
    private String lvrylfMode;

    @Schema(description = "单耗版本号")
    private String ucnsVerno;

    @Schema(description = "报关单商品序号")
    private Integer entryGdsSeqNo;

    @Schema(description = "归类标志")
    private String clyMark;

    @Schema(description = "流转申报表序号")
    private Integer applyTbSeqNo;

    @Schema(description = "最终目的国(地区)")
    private String destinationNat;

    @Schema(description = "修改标志")
    private String modfMark;

    @Schema(description = "备注")
    private String rmk;

    @Schema(description = "来源标识")
    private String param1;
}

