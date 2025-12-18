package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.SalesOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工合同项")
public class ProductionContractItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @NotNull(message = "排产计划ID不能为空")
    @Schema(description = "排产计划ID")
    private Long scheduleId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;

    @Schema(description = "排产计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo schedule;
}
