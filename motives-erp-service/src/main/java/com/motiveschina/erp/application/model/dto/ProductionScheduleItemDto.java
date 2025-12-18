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
@Schema(description = "排产明细")
public class ProductionScheduleItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "排产ID")
    private Long scheduleId;

    @Schema(description = "生产需求ID")
    private Long planItemId;

    @Schema(description = "排产数量")
    private BigDecimal quantity;
}
