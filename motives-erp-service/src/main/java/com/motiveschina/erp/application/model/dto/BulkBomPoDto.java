package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料清单PO号")
public class BulkBomPoDto {

    @Schema(description = "PO号")
    private String po;

    @Schema(description = "数量")
    private Integer quantity;
}
