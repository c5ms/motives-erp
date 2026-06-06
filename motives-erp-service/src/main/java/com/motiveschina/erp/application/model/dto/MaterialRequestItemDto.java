package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderItemVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import com.motiveschina.erp.application.model.vo.VasBomItemVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料需求明细")
public class MaterialRequestItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求 ID")
    private Long materialRequestId;

    @Schema(description = "需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal demandQty;

    @Schema(description = "采购单耗", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal purchaseConsumption;

    @Schema(description = "大货单耗", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal productionConsumption;

    @Schema(description = "生产需求数量", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal productionDemandQty;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "大货物料 ID")
    private Long bulkMaterialId;

    @Schema(description = "大货订单明细 ID")
    private Long bulkOrderItemId;

    @Schema(description = "大货订单明细信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderItemVo bulkOrderItem;

    @Schema(description = "VAS物料需求行 ID")
    private Long vasBomItemId;

    @Schema(description = "VAS物料需求行信息", accessMode = Schema.AccessMode.READ_ONLY)
    private VasBomItemVo vasBomItem;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

}
