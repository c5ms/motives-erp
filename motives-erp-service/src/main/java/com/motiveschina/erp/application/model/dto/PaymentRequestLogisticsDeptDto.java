package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "付款申请部门费用")
public class PaymentRequestLogisticsDeptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物流账单部门费用ID")
    private Long logisticsBillRequestDeptId;

    @Schema(description = "物流账单ID")
    private Long logisticsBillRequestId;

    @Schema(description = "物流账单编号")
    private String logisticsBillRequestNo;

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "费用金额")
    private BigDecimal amount;
}