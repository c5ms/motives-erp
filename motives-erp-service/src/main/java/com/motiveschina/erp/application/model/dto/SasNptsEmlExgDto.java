package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加贸手册成品表体")
public class SasNptsEmlExgDto {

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
    private String nat;
    private String lvyrlfMode;
    private String gdsAtr;
    private String modfMark;
    private String rmk;
    private BigDecimal expQty;
    private BigDecimal theorRemainExpQty;
}
