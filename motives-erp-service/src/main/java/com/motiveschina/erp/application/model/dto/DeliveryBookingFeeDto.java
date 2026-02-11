package com.motiveschina.erp.application.model.dto;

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
@Schema(description = "订舱费用预计")
public class DeliveryBookingFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "订舱ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long deliveryBookingId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}
