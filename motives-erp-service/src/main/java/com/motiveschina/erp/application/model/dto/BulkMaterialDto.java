package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialAcquireType;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialProgress;
import com.motiveschina.erp.domain.bulk.bom.BulkMaterialStatus;
import com.motiveschina.erp.domain.shared.model.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 大货物料 DTO。
 */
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

    @Schema(description = "用途")
    private String purpose;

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

    @Schema(description = "采购单耗")
    private BigDecimal purchaseConsumption;

    @Schema(description = "大货单耗")
    private BigDecimal productionConsumption;

    @Schema(description = "是否按 SKU 配置物料")
    private Boolean isSkuBased;

    @Schema(description = "SKU 物料配置")
    private List<BulkMaterialSkuConfigDto> skuConfigs;

    @Schema(description = "客户物料编码")
    private String customerMaterialCode;

    @Schema(description = "是否客户指定物料")
    private Boolean isCustomerSpecified;

    @Schema(description = "BOM ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bomId;

    @Schema(description = "采购岗位ID")
    private Long purchasePositionId;

    @Schema(description = "采购岗位信息", accessMode = Schema.AccessMode.READ_ONLY)
    private PurchasePositionDto purchasePosition;
}
