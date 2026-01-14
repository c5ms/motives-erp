package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "物料简单信息")
public class MaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料名称")
    private String name;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "物料来源")
    private MaterialSource source;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @NotBlank(message = "供应商品号不能为空")
    @Size(max = 100, message = "供应商品号长度不能超过100个字符")
    @Schema(description = "供应商品号")
    private String supplierMaterialNo;

    @Size(max = 100, message = "公司内部品号长度不能超过100个字符")
    @Schema(description = "公司内部品号")
    private String internalMaterialNo;

    @Size(max = 100, message = "客户品号长度不能超过100个字符")
    @Schema(description = "客户品号")
    private String customerMaterialNo;

    @Schema(description = "采购单位")
    private String purchaseUnit;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "采购价格",accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchasePrice;

    @Schema(description = "基本单位")
    private String baseUnit;

    @Schema(description = "开票品名")
    private String invoiceName;

    @Schema(description = "报关品名")
    private String customsName;

    @Schema(description = "规格说明")
    private String specification;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "克重g/m²")
    private BigDecimal weight;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "备注")
    private String remark;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "状态")
    private com.motiveschina.erp.domain.common.material.MaterialStatus status;

    @Schema(description = "客户ID")
    private Long customerId;
}

