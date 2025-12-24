package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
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
@Schema(description = "订单物料简单信息")
public class SalesOrderMaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料类型")
    private String subcategory;

    @Schema(description = "规格说明")
    private String specification;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "单用量")
    private BigDecimal consumption;

    @Schema(description = "损耗")
    private BigDecimal lossRate;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "幅宽")
    private String width;

    @Schema(description = "克重")
    private BigDecimal gramWeight;
}

