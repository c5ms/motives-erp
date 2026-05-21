package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialTypeVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.sys.material.MaterialNature;
import com.motiveschina.erp.domain.sys.material.MaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料")
public class MaterialDto {
    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料编码", accessMode = Schema.AccessMode.READ_ONLY)
    private String code;

    @Schema(description = "物料类型", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialCategory category;

    @Schema(description = "物料分类ID")
    private Long typeId;

    @Schema(description = "物料分类", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialTypeVo type;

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

    @Schema(description = "是否客户指定")
    private Boolean isCustomerSpecified;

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
    private String weight;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "起订量")
    private BigDecimal minimumOrderQuantity;

    @Schema(description = "生产周期（天）")
    private Integer productionCycleDays;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Size(max = 50, message = "HS编码长度不能超过50个字符")
    @Schema(description = "HS编码")
    private String hsCode;

    @Size(max = 500, message = "规格型号描述长度不能超过500个字符")
    @Schema(description = "规格型号描述")
    private String gdsModelDesc;

    @Size(max = 20, message = "海关单位长度不能超过20个字符")
    @Schema(description = "海关单位")
    private String customsUnit;

    @Size(max = 50, message = "境内货源地长度不能超过50个字符")
    @Schema(description = "境内货源地")
    private String domesticSource;

    @Schema(description = "报关信息更新时间")
    private java.time.LocalDateTime customsAt;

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

    @Schema(description = "物料开发单ID")
    private Long materialDevOrderId;

    @Schema(description = "物料开发单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialDevOrderNo;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;
}

