package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import com.motiveschina.erp.application.model.vo.CustomerVo;
import com.motiveschina.erp.application.model.vo.MaterialPurchaseOrderVo;
import com.motiveschina.erp.application.model.vo.MaterialVo;
import com.motiveschina.erp.application.model.vo.StyleVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "库存调拨单明细")
public class InventoryTransferOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @NotNull(message = "源库存不能为空")
    @Schema(description = "源库存 ID（出库库存）")
    private Long sourceInventoryId;

    @Schema(description = "目标库存 ID（入库库存，调拨完成后可能新建）")
    private Long targetInventoryId;

    @Schema(description = "目标库存信息", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryDto targetInventory;

    @Schema(description = "物料调拨 ID")
    private Long materialTransferId;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerVo customer;

    @Schema(description = "大货订单 ID")
    private Long bulkOrderId;

    @Schema(description = "大货订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "物料采购单 ID")
    private Long purchaseOrderId;

    @Schema(description = "物料采购单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialPurchaseOrderVo purchaseOrder;

    @Schema(description = "物料 ID")
    private Long materialId;

    @Schema(description = "物料信息", accessMode = Schema.AccessMode.READ_ONLY)
    private MaterialVo material;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "款式信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleVo style;

    @NotNull(message = "调拨数量不能为空")
    @Schema(description = "调拨数量")
    private BigDecimal quantity;
}
