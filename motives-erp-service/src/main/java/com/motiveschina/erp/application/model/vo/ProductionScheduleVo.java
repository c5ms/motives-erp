package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.plan.production.ProductionScheduleStatus;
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
@Schema(description = "排产计划简单信息")
public class ProductionScheduleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "总排产数量")
    private Integer quantity;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus status;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "主面料到场日")
    private LocalDate fabricArrivalDate;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "单价币种")
    private String currency;

    @Schema(description = "总成本")
    private BigDecimal totalAmount;
}
