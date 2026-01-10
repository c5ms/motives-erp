package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkMaterialVo;
import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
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
@Schema(description = "物料需求计划明细")
public class MaterialPlanItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求计划ID")
    private Long planId;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "采购数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseQty;

    @Schema(description = "调拨数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal transferQty;

    @Schema(description = "待获取数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal pendingQty;

    @Schema(description = "物料颜色", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialColor;

    @Schema(description = "物料尺码", accessMode = Schema.AccessMode.READ_ONLY)
    private String materialSize;

    @Schema(description = "物料单用量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialConsumption;

    @Schema(description = "物料损耗率", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal materialLossRate;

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
