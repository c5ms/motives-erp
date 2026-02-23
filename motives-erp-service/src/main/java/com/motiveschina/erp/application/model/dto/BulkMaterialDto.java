package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.material.BulkMaterialAcquireType;
import com.motiveschina.erp.domain.bulk.material.BulkMaterialProgress;
import com.motiveschina.erp.domain.bulk.material.BulkMaterialStatus;
import com.motiveschina.erp.domain.sys.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "大货物料清单物料")
public class BulkMaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "物料描述")
    private String name;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "采购类型")
    private BulkMaterialAcquireType acquireType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "采购进展")
    private BulkMaterialProgress progress;

    @Schema(description = "状态")
    private BulkMaterialStatus status;

    @Schema(description = "报价单耗")
    private BigDecimal quotationConsumption;

    @Schema(description = "订料单耗")
    private BigDecimal orderConsumption;

    @Schema(description = "是否分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "是否按SKU配置物料")
    private Boolean isSkuBased;

    @Schema(description = "SKU物料配置")
    private List<BulkMaterialSkuConfigDto> skuConfigs;

    @Schema(description = "物料分用量明细")
    private List<BulkMaterialConsumptionDto> consumptions;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "是否客户指定物料")
    private Boolean isCustomerSpecified;

    @Schema(description = "BOM ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bomId;
}

