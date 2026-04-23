package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "走货成本单保存命令")
public class BulkShipmentCostSaveCommand {

    @NotNull(message = "ID不能为空")
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "出运成本")
    private BigDecimal shippingCost;

    @Schema(description = "佣金比例1（百分比，如5表示5%）")
    private BigDecimal commissionRate1;

    @Schema(description = "佣金比例2（百分比，如5表示5%）")
    private BigDecimal commissionRate2;

    @Schema(description = "出口报关日期")
    private LocalDate customsDeclarationDate;

    @Schema(description = "其他杂费（美元）")
    private BigDecimal otherCost;

    @Schema(description = "物料出口费用(USD)")
    private BigDecimal materialExportCostUsd;

    @Schema(description = "关联其他费用ID列表")
    private List<Long> otherFeeIds;
}