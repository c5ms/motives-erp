package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.bulk.material.BulkMaterialStatus;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "订单物料简单信息")
public class BulkMaterialVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料类型")
    private String type;

    @Schema(description = "状态")
    private BulkMaterialStatus status;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "报价单耗")
    private BigDecimal quotationConsumption;

    @Schema(description = "订料单耗")
    private BigDecimal orderConsumption;

    @Schema(description = "是否分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "是否按SKU配置物料")
    private Boolean isSkuBased;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "排序")
    private Integer sortNum;

    @Schema(description = "采购进展")
    private com.motiveschina.erp.domain.bulk.material.BulkMaterialProgress progress;

    @Schema(description = "获取方式")
    private com.motiveschina.erp.domain.bulk.material.BulkMaterialAcquireType acquireType;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "是否客户指定物料")
    private Boolean isCustomerSpecified;

}

