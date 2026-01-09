package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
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

    @NotBlank(message = "名称不能为空")
    @Size(max = 200, message = "名称长度不能超过200个字符")
    @Schema(description = "名称")
    private String name;

    @NotNull(message = "物料类型不能为空")
    @Schema(description = "物料类型")
    private MaterialCategory category;

    @NotBlank(message = "物料分类不能为空")
    @Size(max = 100, message = "物料分类长度不能超过100个字符")
    @Schema(description = "物料分类")
    private String type;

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

    @Schema(description = "物料来源")
    private MaterialSource source;

    @Schema(description = "客户ID")
    private Long customerId;

    @Size(max = 50, message = "采购单位长度不能超过50个字符")
    @Schema(description = "采购单位")
    private String purchaseUnit;

    @Size(max = 20, message = "采购币种长度不能超过20个字符")
    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Schema(description = "采购价格",accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchasePrice;

    @Size(max = 50, message = "基本单位长度不能超过50个字符")
    @Schema(description = "基本单位")
    private String baseUnit;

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

    @Size(max = 50, message = "幅宽长度不能超过50个字符")
    @Schema(description = "幅宽(m)")
    private String width;

    @Schema(description = "克重g/m²")
    private BigDecimal weight;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "特价")
    private Boolean specialPrice;

    @Schema(description = "状态")
    private MaterialStatus status;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "价格列表", accessMode = Schema.AccessMode.READ_ONLY)
    private java.util.List<MaterialPriceDto> prices;
}

