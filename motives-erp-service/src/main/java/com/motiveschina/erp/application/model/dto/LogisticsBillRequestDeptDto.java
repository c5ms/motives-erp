package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物流账单部门绑定")
public class LogisticsBillRequestDeptDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物流账单ID")
    private Long logisticsBillRequestId;

    @Schema(description = "物流账单编号")
    private String logisticsBillRequestNo;

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "部门名称")
    private String deptName;

    @Schema(description = "付款方ID（公司ID）")
    private Long companyId;

    @Schema(description = "付款方")
    private CompanyDto company;

    @Schema(description = "费用总额")
    private BigDecimal amount;

    @Schema(description = "是否已付款")
    private Boolean isPaid;

    @Schema(description = "关联的付款申请ID")
    private Long paymentRequestId;
}