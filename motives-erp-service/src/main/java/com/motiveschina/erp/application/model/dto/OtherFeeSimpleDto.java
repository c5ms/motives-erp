package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.core.model.PayeeType;
import io.swagger.v3.oas.annotations.media.Schema;
import com.motiveschina.erp.domain.core.model.FeeType;

import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "费用简要信息（成本单明细展示用）")
public class OtherFeeSimpleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "单据编号")
    private String no;

    @Schema(description = "费用类型")
    private FeeType feeType;

    @Schema(description = "费用金额")
    private BigDecimal amount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "金额(USD)")
    private BigDecimal amountUsd;

    @Schema(description = "付款方公司ID")
    private Long payerCompanyId;

    @Schema(description = "付款方公司名称")
    private String payerCompanyName;

    @Schema(description = "收款方类型")
    private PayeeType payeeType;

    @Schema(description = "收款方ID")
    private Long payeeId;

    @Schema(description = "收款方名称")
    private String payeeName;

    @Schema(description = "备注")
    private String remark;
}
