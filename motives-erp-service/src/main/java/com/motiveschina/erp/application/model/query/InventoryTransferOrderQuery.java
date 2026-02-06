package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.InventoryTransferOrderStatus;
import com.motiveschina.erp.domain.inventory.InventoryTransferOrderBizType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "库存调拨查询条件")
public class InventoryTransferOrderQuery {
    @Schema(description = "调拨单号")
    private String no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "业务类型")
    private InventoryTransferOrderBizType type;

    @Schema(description = "源工厂ID")
    private Long sourceFactoryId;

    @Schema(description = "目标工厂ID")
    private Long targetFactoryId;

    @Schema(description = "状态")
    private InventoryTransferOrderStatus status;
}
