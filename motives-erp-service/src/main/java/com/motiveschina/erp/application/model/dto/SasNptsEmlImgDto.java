package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加贸手册料件表体")
public class SasNptsEmlImgDto {

    private Long id;
    private Integer gdsSeqNo;
    private String mtpckEndprdType;
    private String gdsMtno;
    private String gdeCd;
    private String gdsNm;
    private String endprdGdsSpcfModelDesc;
    private String dclUnit;
    private String lawfUnit;
    private String secdLawfUnit;
    private BigDecimal dclQty;
    private BigDecimal dclUprcAmt;
    private BigDecimal dclTotalAmt;
    private String dclCurr;
    private String natcd;
    private String lvyrlfMode;
    private String adjmtrMark;
    private String gdsAtrcd;
    private String modfMark;
    private String sourceMark;
    private String rmk;
    private BigDecimal impQty;
    private BigDecimal theorRemainImpQty;
    private BigDecimal expConsumeQty;
    private BigDecimal theorRemainExpConsumeQty;
}
