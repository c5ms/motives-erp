package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "加贸手册单耗表体")
public class SasNptsEmlConsumeDto {

    private Long id;
    private Integer endprdSeqNo;
    private String endprdGdsMtno;
    private Integer mtpckSeqNo;
    private String mtpckGdsMtno;
    private String ucnsVerno;
    private BigDecimal ucnsQty;
    private BigDecimal netUseupQty;
    private BigDecimal tgblLossRate;
    private BigDecimal intgbLossRate;
    private String ucnsDclStu;
    private String modfMark;
    private BigDecimal bondMtpckPrpr;
    private String etpsExeMark;
    private String rmk;
    private Integer gseqNo;
    private String endprdGdeCd;
    private String endprdGdsNm;
    private String mtpckGdeCd;
    private String mtpckGdsNm;
    private BigDecimal mtpckUcnsQty;
}
