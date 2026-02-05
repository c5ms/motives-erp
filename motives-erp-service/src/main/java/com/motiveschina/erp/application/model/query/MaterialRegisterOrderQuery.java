package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.material.manage.MaterialRegisterOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料登记单查询条件")
public class MaterialRegisterOrderQuery {

    @Schema(description = "物料分类")
    private String type;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "供应商品号")
    private String supplierArticle;

    @Schema(description = "我司品号")
    private String internalArticle;

    @Schema(description = "状态")
    private MaterialRegisterOrderStatus status;

    @Schema(description = "物料类型")
    private MaterialCategory category;
}
