package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.SupplierVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.common.material.MaterialNature;
import com.motiveschina.erp.domain.common.material.MaterialSource;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
@Schema(description = "物料登记单")
public class MaterialRegisterOrderDto {

    @Schema(description = "ID")
    private Long id;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "登记单号", accessMode = Schema.AccessMode.READ_ONLY)
    private No no;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialRegisterOrderStatus status;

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

    @Size(max = 100)
    @Schema(description = "供应商品号")
    private String supplierArticle;

    @Size(max = 100)
    @Schema(description = "客户品号")
    private String customerArticle;

    @Schema(description = "物料来源")
    private MaterialSource source;

    @Size(max = 50)
    @Schema(description = "采购单位")
    private String purchaseUnit;

    @Size(max = 20)
    @Schema(description = "采购币种")
    private String purchaseCurrency;

    @Size(max = 50)
    @Schema(description = "使用单位")
    private String baseUnit;

    @Size(max = 200)
    @Schema(description = "开票品名")
    private String invoiceName;

    @Size(max = 200)
    @Schema(description = "加工方式")
    private String technique;

    @Size(max = 100)
    @Schema(description = "纱织")
    private String construction;

    @Size(max = 100)
    @Schema(description = "密度")
    private String density;

    @Size(max = 100)
    @Schema(description = "成分")
    private String composition;

    @Size(max = 200)
    @Schema(description = "成分（英）")
    private String compositionEn;

    @Size(max = 300)
    @Schema(description = "开票品名（英）")
    private String invoiceNameEn;

    @Schema(description = "克重g/m²")
    private BigDecimal weight;

    @Schema(description = "采购转换比率")
    private BigDecimal conversionRate;

    @Schema(description = "起订量")
    private BigDecimal minimumOrderQuantity;

    @Schema(description = "生产周期（天）")
    private Integer productionCycleDays;

    @Size(max = 500)
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "明细行")
    private List<MaterialRegisterOrderItemDto> items;

    @Schema(description = "供应商信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SupplierVo supplier;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;
}
