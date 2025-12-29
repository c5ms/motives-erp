package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.domain.common.material.SupplierMaterialStatus;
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
@Schema(description = "供应商物料简单信息")
public class SupplierMaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商品号")
    private String supplierProductNo;

    @Schema(description = "公司内部品号")
    private String internalProductNo;

    @Schema(description = "采购单位")
    private String unit;

    @Schema(description = "开票品名")
    private String invoiceName;

    @Schema(description = "报关品名")
    private String customsName;

    @Schema(description = "规格说明")
    private String specification;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "克重g/m²")
    private BigDecimal gramWeight;

    @Schema(description = "纱织")
    private String yarnCount;

    @Schema(description = "密度")
    private String density;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "状态")
    private SupplierMaterialStatus status;

    @Schema(description = "默认价格")
    private SupplierMaterialPrice defaultPrice;

    @Schema(description = "最新价格")
    private SupplierMaterialPrice latestPrice;
}
