package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.purchase.plan.MaterialPlanPurpose;
import com.motiveschina.erp.domain.purchase.plan.MaterialScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料满足计划简单信息")
public class MaterialScheduleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求计划ID")
    private Long planId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;


    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "计划数量")
    private BigDecimal scheduleQty;

    @Schema(description = "有效数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal effectiveQty;

    @Schema(description = "收货数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal receivedQty;

    @Schema(description = "采购单价")
    private BigDecimal unitPrice;

    @Schema(description = "采购币种",accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchaseContractVo contract;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialScheduleStatus status;

    @Schema(description = "目的")
    private MaterialPlanPurpose purpose;

    @Schema(description = "物料颜色", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialColor;

    @Schema(description = "物料尺码", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialSize;

    @Schema(description = "备注")
    private String remark;
}

