package com.motiveschina.erp.application.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.core.model.MaterialCategory;
import com.motiveschina.erp.domain.develop.bom.SampleBomAcquireType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "样品BOM明细")
public class SampleBomDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "样品单ID")
    private Long sampleOrderId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息")
    private MaterialVo material;

    @Schema(description = "物料分类")
    private MaterialCategory category;

    @Schema(description = "采购单耗")
    private BigDecimal purchaseConsumption;

    @Schema(description = "来源类型")
    private SampleBomAcquireType acquireType;

    @Schema(description = "是否分色分码")
    private Boolean isSkuBased;

    @Schema(description = "SKU配置")
    private List<SampleBomSkuConfigDto> skuConfigs;

    @Schema(description = "总需求量")
    private BigDecimal totalDemandQty;

    @Schema(description = "是否齐备")
    private Boolean isReady;

    @Schema(description = "齐备来源：PURCHASED/MANUAL/CUSTOMER")
    private String readySource;

    @Schema(description = "是否有样料申请单", accessMode = Schema.AccessMode.READ_ONLY)
    private Boolean hasMaterialRequests;

    @Schema(description = "样料申请单完成数量", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer completedRequestCount;

    @Schema(description = "样料申请单总数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer totalRequestCount;

    @Schema(description = "备注")
    private String remark;
}
