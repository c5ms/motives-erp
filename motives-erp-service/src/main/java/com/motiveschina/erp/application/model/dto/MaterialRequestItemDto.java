package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料需求明细")
public class MaterialRequestItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long planId;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "订料单耗", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialConsumption;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "大货物料ID")
    private Long bulkMaterialId;

    @Schema(description = "大货订单明细ID")
    private Long bulkOrderItemId;

    @Schema(description = "大货订单明细信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderItemVo bulkOrderItem;

    @Schema(description = "客户ID")
    private Long customerId;

}
