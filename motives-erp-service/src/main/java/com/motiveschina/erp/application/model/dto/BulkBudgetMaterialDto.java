package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "大货预算物料")
public class BulkBudgetMaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "部位")
    private String part;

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

    @Schema(description = "重量")
    private BigDecimal weight;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "物料描述")
    private String name;

    @Schema(description = "单耗")
    private BigDecimal consumption;

    @Schema(description = "物料品号")
    private String materialCode;

    @Schema(description = "物料名称")
    private String materialName;

    @Schema(description = "物料颜色")
    private String materialColor;

    @Schema(description = "物料规格")
    private String materialSpecification;

    @Schema(description = "使用单位（业务字典）")
    private String useUnit;

    @Schema(description = "转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "采购单价")
    private BigDecimal purchasePrice;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "去税金额")
    private BigDecimal amountExcludingTax;

    @Schema(description = "含税金额")
    private BigDecimal amountIncludingTax;

    @Schema(description = "美元去税金额")
    private BigDecimal usdAmountExcludingTax;

    @Schema(description = "美元含税金额")
    private BigDecimal usdAmountIncludingTax;

    @Schema(description = "税率")
    private BigDecimal taxRate;
}

