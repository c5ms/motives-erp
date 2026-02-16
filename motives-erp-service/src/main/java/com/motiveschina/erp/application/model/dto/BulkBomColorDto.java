package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料清单颜色")
public class BulkBomColorDto {

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "数量")
    private Integer quantity;
}
