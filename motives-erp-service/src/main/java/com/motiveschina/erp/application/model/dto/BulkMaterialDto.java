package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.common.material.MaterialCategory;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialAcquireType;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialProgress;
import com.motiveschina.erp.domain.plan.bulk.BulkMaterialStatus;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "订单执行计划物料")
public class BulkMaterialDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "类型")
    private MaterialCategory category;

    @Schema(description = "物料描述")
    private String name;

    @Schema(description = "部位")
    private String part;

    @Schema(description = "物料类型")
    private String type;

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

    @Schema(description = "用量")
    private BigDecimal consumption;

    @Schema(description = "是否分用量")
    private Boolean isConsumptionSeparated;

    @Schema(description = "是否按SKU配置物料")
    private Boolean isSkuBased;

    @Schema(description = "损耗(%)")
    private BigDecimal lossRate;

    @Schema(description = "SKU物料配置")
    private List<BulkMaterialSkuConfigDto> skuConfigs;

    @Schema(description = "物料分用量明细")
    private List<BulkMaterialConsumptionDto> consumptions;
}

