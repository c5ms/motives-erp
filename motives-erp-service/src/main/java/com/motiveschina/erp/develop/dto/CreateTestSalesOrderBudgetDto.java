package com.motiveschina.erp.develop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建测试订单预算")
public class CreateTestSalesOrderBudgetDto {

    @Schema(description = "单件加工费")
    private BigDecimal processingFee;

    @Schema(description = "单件物料费")
    private BigDecimal materialFee;

    @Schema(description = "单件运输费")
    private BigDecimal shippingFee;

    @Schema(description = "单件管理费")
    private BigDecimal managementFee;

    @Schema(description = "单件其他费")
    private BigDecimal otherFee;

    @Schema(description = "预算单价")
    private BigDecimal unitPrice;
}
