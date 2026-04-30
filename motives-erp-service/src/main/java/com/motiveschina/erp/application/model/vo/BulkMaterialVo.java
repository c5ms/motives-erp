package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.bom.BulkMaterialStatus;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "订单物料简单信息")
public class BulkMaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "用途")
    private String purpose;

    @Schema(description = "物料类型")
    private String type;

    @Schema(description = "状态")
    private BulkMaterialStatus status;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "报价单耗")
    private BigDecimal quotationConsumption;

    @Schema(description = "采购单耗")
    private BigDecimal purchaseConsumption;

    @Schema(description = "大货单耗")
    private BigDecimal productionConsumption;

    @Schema(description = "是否按 SKU 配置物料")
    private Boolean isSkuBased;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "排序")
    private Integer sortNum;

    @Schema(description = "采购进展")
    private com.motiveschina.erp.domain.bulk.bom.BulkMaterialProgress progress;

    @Schema(description = "获取方式")
    private com.motiveschina.erp.domain.bulk.bom.BulkMaterialAcquireType acquireType;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "是否客户指定物料")
    private Boolean isCustomerSpecified;

}

