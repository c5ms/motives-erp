package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.domain.common.material.MaterialCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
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
@Schema(description = "物料需求计划")
public class MaterialPlanDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "已获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal acquiredQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "用料ID")
    private Long bulkMaterialId;

    @Schema(description = "用料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkMaterialVo bulkMaterial;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "是否采购完成")
    private Boolean purchaseCompleted;

    @Schema(description = "物料分类")
    private MaterialCategory materialCategory;

    @Valid
    @Schema(description = "需求明细")
    private List<MaterialPlanItemDto> items;
}
