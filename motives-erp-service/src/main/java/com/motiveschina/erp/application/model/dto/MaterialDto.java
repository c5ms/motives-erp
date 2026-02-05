package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialNature;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.common.material.MaterialStatus;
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
@Schema(description = "物料")
public class MaterialDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料编码", accessMode = Schema.AccessMode.READ_ONLY)
    private String code;

    @Schema(description = "物料类型", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory category;

    @NotNull(message = "物料分类不能为空")
    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "物料分类路径", accessMode = Schema.AccessMode.READ_ONLY)
    private String path;

    @Schema(description = "性质", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialNature nature;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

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

    @Schema(description = "物料来源")
    private MaterialSource source;

    @Size(max = 50, message = "采购单位长度不能超过50个字符")
    @Schema(description = "采购单位")
    private String purchaseUnit;

    @Size(max = 20, message = "采购币种长度不能超过20个字符")
    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Size(max = 50, message = "基本单位长度不能超过50个字符")
    @Schema(description = "基本单位")
    private String baseUnit;

    @Size(max = 200, message = "开票品名长度不能超过200个字符")
    @Schema(description = "开票品名")
    private String invoiceName;

    @Size(max = 200, message = "加工方式长度不能超过200个字符")
    @Schema(description = "加工方式")
    private String technique;

    @Size(max = 100, message = "纱织长度不能超过100个字符")
    @Schema(description = "纱织")
    private String construction;

    @Size(max = 100, message = "密度长度不能超过100个字符")
    @Schema(description = "密度")
    private String density;

    @Size(max = 100, message = "成分长度不能超过100个字符")
    @Schema(description = "成分")
    private String composition;

    @Size(max = 200, message = "成分（英）长度不能超过200个字符")
    @Schema(description = "成分（英）")
    private String compositionEn;

    @Size(max = 300, message = "开票品名（英）长度不能超过300个字符")
    @Schema(description = "开票品名（英）")
    private String invoiceNameEn;

    @Size(max = 50, message = "规格长度不能超过50个字符")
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

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Size(max = 100, message = "颜色（英）长度不能超过100个字符")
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

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;
}

