package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.sys.material.MaterialStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料查询条件")
public class MaterialQuery {

    @Schema(description = "物料ID")
    private Long id;

    @Schema(description = "物料分类ID")
    private String typeId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "供应商品号")
    private String supplierArticle;

    @Schema(description = "客户品号")
    private String customerArticle;

    @Schema(description = "我司品号")
    private String internalArticle;

    @Schema(description = "关键字（搜索供应商品号和我司品号）")
    private String keyword;

    @Schema(description = "状态")
    private MaterialStatus status;

    @Schema(description = "物料开发单ID")
    private Long materialDevOrderId;

    @Schema(description = "是否未绑定开发单")
    private Boolean unboundOnly;

    @Schema(description = "是否要求有启用的价格")
    private Boolean requireEnabledPrice;
}

