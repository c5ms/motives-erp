package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.order.SalesOrderMaterialAcquireType;
import com.motiveschina.erp.domain.order.SalesOrderMaterialProgress;
import com.motiveschina.erp.domain.order.SalesOrderMaterialStatus;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialColorDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialSizeDto;
import com.motiveschina.erp.application.model.dto.SalesOrderMaterialConsumptionDto;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单执行计划物料")
public class SalesOrderMaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "二级分类")
    private String subcategory;

    @NotNull(message = "物料ID不能为空")
    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "规格说明")
    private String specification;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "克重g/m²")
    private BigDecimal gramWeight;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "采购类型")
    private SalesOrderMaterialAcquireType acquireType;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "预算单价")
    private BigDecimal budgetPrice;

    @Schema(description = "是否超预算")
    private Boolean isOverBudget;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "采购进展")
    private SalesOrderMaterialProgress progress;

    @Schema(description = "状态")
    private SalesOrderMaterialStatus status;

    @Schema(description = "用量")
    private BigDecimal consumption;

    @Schema(description = "是否分色")
    private Boolean isColorSeparated;

    @Schema(description = "是否分码")
    private Boolean isSizeSeparated;

    @Schema(description = "是否分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "损耗(%)")
    private BigDecimal lossRate;

    @Schema(description = "需求数量")
    private BigDecimal demandQty;

    @Schema(description = "排序")
    private Integer sortNum;

    @Schema(description = "统配颜色")
    private String color;

    @Schema(description = "统配尺码")
    private String size;

    @Schema(description = "物料分色明细")
    private List<SalesOrderMaterialColorDto> colors;

    @Schema(description = "物料分码明细")
    private List<SalesOrderMaterialSizeDto> sizes;

    @Schema(description = "物料分用量明细")
    private List<SalesOrderMaterialConsumptionDto> consumptions;
}

