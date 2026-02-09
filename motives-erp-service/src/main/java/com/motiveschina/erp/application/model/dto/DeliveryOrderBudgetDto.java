package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.logistics.order.DeliveryOrderBudgetStatus;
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
@Schema(description = "货运单预计费用")
public class DeliveryOrderBudgetDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "货运单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deliveryOrderId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private DeliveryOrderBudgetStatus status;
}
