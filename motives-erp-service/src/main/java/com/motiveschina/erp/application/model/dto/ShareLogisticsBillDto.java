package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "共享账单-账单明细")
public class ShareLogisticsBillDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "部门ID")
    private Long deptId;

    @Schema(description = "部门名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String deptName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称", accessMode = Schema.AccessMode.READ_ONLY)
    private String customerShortName;

    @Schema(description = "物流公司ID")
    private Long forwarderId;

    @Schema(description = "物流公司简称", accessMode = Schema.AccessMode.READ_ONLY)
    private String forwarderShortName;

    @Schema(description = "运单号")
    private String waybillNo;

    @Schema(description = "业务日期")
    private String businessDate;

    @Schema(description = "发货地")
    private String origin;

    @Schema(description = "目的地")
    private String destination;

    @Schema(description = "寄件人")
    private String sender;

    @Schema(description = "收件人")
    private String receiver;

    @Schema(description = "计费重量")
    private String chargeWeight;

    @Schema(description = "实际重量")
    private String actualWeight;

    @Schema(description = "体积")
    private String volume;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "费用类型/账单类型")
    private String feeType;

    @Schema(description = "原始金额")
    private BigDecimal originalAmount;

    @Schema(description = "折扣/促销金额")
    private BigDecimal discountAmount;

    @Schema(description = "结算金额")
    private BigDecimal settleAmount;

    @Schema(description = "明细状态")
    private String status;
}
