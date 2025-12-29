package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.SupplierMaterialPrice;
import com.motiveschina.erp.domain.common.material.SupplierMaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "供应商物料")
public class SupplierMaterialDto {
    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200个字符")
    @Schema(description = "名称")
    private String name;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料分类", accessMode = Schema.AccessMode.READ_ONLY)
    private String type;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @NotBlank(message = "供应商品号不能为空")
    @Size(max = 100, message = "供应商品号长度不能超过100个字符")
    @Schema(description = "供应商品号")
    private String supplierProductNo;

    @Size(max = 100, message = "公司内部品号长度不能超过100个字符")
    @Schema(description = "公司内部品号")
    private String internalProductNo;

    @Size(max = 50, message = "采购单位长度不能超过50个字符")
    @Schema(description = "采购单位")
    private String unit;

    @Size(max = 200, message = "开票品名长度不能超过200个字符")
    @Schema(description = "开票品名")
    private String invoiceName;

    @Size(max = 200, message = "报关品名长度不能超过200个字符")
    @Schema(description = "报关品名")
    private String customsName;

    @Size(max = 200, message = "规格说明长度不能超过200个字符")
    @Schema(description = "规格说明")
    private String specification;

    @Size(max = 100, message = "成分长度不能超过100个字符")
    @Schema(description = "成分")
    private String composition;

    @Size(max = 50, message = "颜色长度不能超过50个字符")
    @Schema(description = "颜色")
    private String color;

    @Size(max = 50, message = "幅宽长度不能超过50个字符")
    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "克重g/m²")
    private BigDecimal gramWeight;

    @Size(max = 50, message = "纱织长度不能超过50个字符")
    @Schema(description = "纱织")
    private String yarnCount;

    @Size(max = 50, message = "密度长度不能超过50个字符")
    @Schema(description = "密度")
    private String density;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "状态")
    private SupplierMaterialStatus status;

    @Schema(description = "默认价格")
    private SupplierMaterialPrice defaultPrice;

    @Schema(description = "最新价格", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierMaterialPrice latestPrice;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "物料字典信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;
}
