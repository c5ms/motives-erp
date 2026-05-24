package com.motiveschina.erp.application.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ExportOrderPreviewDto {
    private CusDeclareHeadDto head;

    @Data
    public static class CusDeclareHeadDto {
        private String invNo;
        private String decNo;
        private String ieDate;
        private String tradeName;
        private String tradeCode;
        private String overseasConsigneeName;
        private String overseasConsignorName;
        private String dclEtpsName;
        private String dclEtpsCode;
        private String inputEtpsName;
        private String declareErName;
        private String tradeCountry;
        private String trafMode;
        private String trafName;
        private String voyNo;
        private String billNo;
        private String despPortCode;
        private String distinatePort;
        private String customMaster;
        private String ieCustom;
        private String goodsPlace;
        private String entyPortCode;
        private String supeMode;
        private String cutMode;
        private String transMode;
        private String feeMark;
        private BigDecimal feeRate;
        private String feeCurr;
        private String insurMark;
        private BigDecimal insurRate;
        private String insurCurr;
        private String otherMark;
        private BigDecimal otherRate;
        private String otherCurr;
        private Integer packNm;
        private BigDecimal grossWet;
        private BigDecimal netWt;
        private String wrapType;
        private String manualNo;
        private String rltManualNo;
        private String licenseNo;
        private String contrNo;
        private String markNo;
        private String remark;
        private List<CusDeclareGoodDto> cusDeclareGoods;
    }

    @Data
    public static class CusDeclareGoodDto {
        private Integer gdsNo;
        private String gdsHsCode;
        private String gdsName;
        private String gdsModelDesc;
        private BigDecimal declQty;
        private String declUnit;
        private BigDecimal declPrice;
        private BigDecimal declPriceTotal;
        private String declCurr;
        private String originCountry;
        private String dutyMode;
        private String styleNo;
        private String styleName;
        private String materialCode;
        private String materialName;
    }
}
