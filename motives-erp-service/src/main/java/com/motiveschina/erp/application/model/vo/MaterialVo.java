package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialNature;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料简单信息")
public class MaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模式版本")
    private int schemaVersion;

    @Schema(description = "物料编码")
    private String code;

    @Schema(description = "物料类型")
    private MaterialCategory category;

    @Schema(description = "物料性质")
    private MaterialNature nature;

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

    @NotBlank(message = "供应商品号不能为空")
    @Size(max = 100, message = "供应商品号长度不能超过100个字符")
    @Schema(description = "供应商品号")
    private String supplierArticle;

    @Size(max = 100, message = "公司内部品号长度不能超过100个字符")
    @Schema(description = "公司内部品号")
    private String internalArticle;

    @Size(max = 100, message = "客户品号长度不能超过100个字符")
    @Schema(description = "客户品号")
    private String customerArticle;

    @Schema(description = "采购单位")
    private String purchaseUnit;

    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "基本单位")
    private String baseUnit;

    @Schema(description = "开票品名")
    private String invoiceName;

    @Schema(description = "加工方式")
    private String technique;

    @Size(max = 100, message = "纱织长度不能超过100个字符")
    @Schema(description = "纱织")
    private String construction;

    @Size(max = 100, message = "密度长度不能超过100个字符")
    @Schema(description = "密度")
    private String density;

    @Schema(description = "成分")
    private String composition;

    @Schema(description = "成分（英）")
    private String compositionEn;

    @Schema(description = "开票品名（英）")
    private String invoiceNameEn;

    @Schema(description = "规格")
    private String specification;

    @Schema(description = "克重g/m²")
    private BigDecimal weight;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "起订量")
    private BigDecimal minimumOrderQuantity;

    @Schema(description = "生产周期（天）")
    private Integer productionCycleDays;

    @Schema(description = "备注")
    private String remark;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "颜色（英）")
    private String colorEn;

    @Schema(description = "价格")
    private BigDecimal price;

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "独家")
    private Boolean exclusivePrice;

    @Schema(description = "状态")
    private MaterialStatus status;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "供应商简称")
    private String supplierShortName;

    @Schema(description = "供应商代码")
    private String supplierCode;

    @Schema(description = "HS编码")
    private String hsCode;

    @Schema(description = "申报要素")
    private String gdsModelDesc;

    @Schema(description = "报关单位")
    private String customsUnit;

    @Schema(description = "物料分类ID")
    private Long typeId;

    @Schema(description = "物料分类名称")
    private String typeName;

    @Schema(description = "物料分类路径")
    private String typePath;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

}

