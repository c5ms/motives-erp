package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 样品BOM SKU配置DTO
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "样品BOM SKU配置")
public class SampleBomSkuConfigDto {

    @Schema(description = "打样条目ID")
    private Long sampleOrderItemId;

    @Schema(description = "条目颜色")
    private String color;

    @Schema(description = "条目尺码")
    private String size;

    @Schema(description = "条目数量")
    private Integer quantity;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "需求量")
    private BigDecimal demandQty;
}