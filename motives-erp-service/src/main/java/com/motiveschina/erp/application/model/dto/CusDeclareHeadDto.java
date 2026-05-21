package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "报关单表头DTO")
public class CusDeclareHeadDto {

    @Schema(description = "发票号")
    private String invNo;

    @Schema(description = "报关单编号")
    private String decNo;

    @Schema(description = "录入单位名称")
    private String inputEtpsName;

    @Schema(description = "录入企业海关编号")
    private String inputEtpsCode;

    @Schema(description = "录入企业社会统一编码")
    private String inputEtpsCodeScc;

    @Schema(description = "申报企业名称")
    private String dclEtpsName;

    @Schema(description = "申报企业海关编号")
    private String dclEtpsCode;

    @Schema(description = "申报企业社会统一编码")
    private String dclEtpsCodeSccd;

    @Schema(description = "申报人姓名")
    private String declareErName;

    @Schema(description = "境内收发货人名称")
    private String tradeName;

    @Schema(description = "境内收发货人海关编号")
    private String tradeCode;

    @Schema(description = "境内收发货人社会统一编码")
    private String tradeCodeScc;

    @Schema(description = "境外收货人名称")
    private String overseasConsigneeName;

    @Schema(description = "境外收货人地址")
    private String overseasConsigneeAddress;

    @Schema(description = "境外发货人名称")
    private String overseasConsignorName;

    @Schema(description = "境外发货人地址")
    private String overseasConsignorAddress;

    @Schema(description = "贸易国别")
    private String tradeCountry;

    @Schema(description = "启运国/运抵国")
    private String tradeAreaCode;

    @Schema(description = "启运港")
    private String despPortCode;

    @Schema(description = "指运港")
    private String distinatePort;

    @Schema(description = "进出口口岸代码")
    private String entyPortCode;

    @Schema(description = "申报地海关")
    private String customMaster;

    @Schema(description = "进出口海关")
    private String ieCustom;

    @Schema(description = "进出口日期")
    private String ieDate;

    @Schema(description = "进出口标志")
    private String ieFlag;

    @Schema(description = "运输方式代码")
    private String trafMode;

    @Schema(description = "运输工具名称")
    private String trafName;

    @Schema(description = "航次号")
    private String voyNo;

    @Schema(description = "提单号")
    private String billNo;

    @Schema(description = "监管方式代码")
    private String supeMode;

    @Schema(description = "征免性质代码")
    private String cutMode;

    @Schema(description = "成交方式代码")
    private String transMode;

    @Schema(description = "运费币制")
    private String feeCurr;

    @Schema(description = "运费标记")
    private String feeMark;

    @Schema(description = "运费/率")
    private BigDecimal feeRate;

    @Schema(description = "保险费币制")
    private String insurCurr;

    @Schema(description = "保险费标记")
    private String insurMark;

    @Schema(description = "保险费/率")
    private BigDecimal insurRate;

    @Schema(description = "杂费币制")
    private String otherCurr;

    @Schema(description = "杂费标志")
    private String otherMark;

    @Schema(description = "杂费/率")
    private BigDecimal otherRate;

    @Schema(description = "包装种类")
    private String wrapType;

    @Schema(description = "件数")
    private BigDecimal packNm;

    @Schema(description = "毛重")
    private BigDecimal grossWet;

    @Schema(description = "净重")
    private BigDecimal netWt;

    @Schema(description = "存放地点")
    private String goodsPlace;

    @Schema(description = "备案号")
    private String manualNo;

    @Schema(description = "关联备案号")
    private String rltManualNo;

    @Schema(description = "许可证编号")
    private String licenseNo;

    @Schema(description = "合同号")
    private String contrNo;

    @Schema(description = "批准文号")
    private String apprNo;

    @Schema(description = "标记唛码")
    private String markNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报关单表体")
    private List<CusDeclareGoodDto> cusDeclareGoods;
}