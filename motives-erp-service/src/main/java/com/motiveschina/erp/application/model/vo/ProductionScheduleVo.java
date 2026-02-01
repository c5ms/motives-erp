package com.motiveschina.erp.application.model.vo;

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
@Schema(description = "生产计划简单信息")
public class ProductionScheduleVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "总排产数量")
    private Integer quantity;

    @Schema(description = "已出运数量")
    private Integer deliveredQty;

    @Schema(description = "交期")
    private LocalDate deliveryDate;

    @Schema(description = "实际裁剪日")
    private LocalDate actualCuttingDate;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "单价币种")
    private String currency;

    @Schema(description = "总成本")
    private BigDecimal totalAmount;

    @Schema(description = "工厂")
    private FactoryVo factory;

    @Schema(description = "订单")
    private BulkOrderVo bulkOrder;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private String contractNo;
}
