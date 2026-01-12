package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "计划颜色")
public class BulkPlanColorDto {

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "数量")
    private Integer quantity;
}
