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
@Schema(description = "物料清单尺码")
public class BulkBomSizeDto {

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "数量")
    private Integer quantity;
}
