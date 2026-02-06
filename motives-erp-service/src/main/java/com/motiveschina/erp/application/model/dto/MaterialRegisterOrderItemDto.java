package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料登记单明细")
public class MaterialRegisterOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @Size(max = 100)
    @Schema(description = "规格")
    private String specification;

    @Size(max = 100)
    @Schema(description = "颜色")
    private String color;

    @Size(max = 100)
    @Schema(description = "颜色（英）")
    private String colorEn;

    @Schema(description = "价格（单价）")
    private BigDecimal price;

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "独家")
    private Boolean exclusivePrice;

    @Size(max = 100)
    @Schema(description = "公司品号")
    private String internalArticle;

    @Schema(description = "已创建物料ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long materialId;
}
