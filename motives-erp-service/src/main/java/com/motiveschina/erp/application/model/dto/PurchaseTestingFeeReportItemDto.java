package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "采购检测费统计表明细项")
public class PurchaseTestingFeeReportItemDto {

    @Schema(description = "付款月份")
    private String paymentMonth;

    @Schema(description = "归属部门ID")
    private Long deptId;

    @Schema(description = "归属部门名称")
    private String deptName;

    @Schema(description = "归属客户ID")
    private Long customerId;

    @Schema(description = "归属客户名称")
    private String customerName;

    @Schema(description = "收款方供应商ID")
    private Long supplierId;

    @Schema(description = "收款方供应商名称")
    private String supplierName;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "成衣检测费金额")
    private BigDecimal garmentTestingFee;

    @Schema(description = "面料检测费金额")
    private BigDecimal fabricTestingFee;

    @Schema(description = "辅料检测费金额")
    private BigDecimal accessoryTestingFee;

    @Schema(description = "合计金额")
    private BigDecimal total;

}