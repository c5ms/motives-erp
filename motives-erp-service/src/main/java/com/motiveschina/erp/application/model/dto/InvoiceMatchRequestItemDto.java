package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "发票匹配登记明细")
public class InvoiceMatchRequestItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "结算项 ID")
    private Long settlementItemId;

    @Schema(description = "发票 ID")
    private Long invoiceId;

    @Schema(description = "匹配单价")
    private BigDecimal matchPrice;

    @Schema(description = "匹配数量")
    private BigDecimal matchQty;

    @Schema(description = "匹配金额")
    private BigDecimal matchAmount;

    @Schema(description = "扣款类型")
    private String deductionType;

    @Schema(description = "扣款说明")
    private String deductionRemark;

    @Schema(description = "扣款金额")
    private BigDecimal deductionAmount;
}
