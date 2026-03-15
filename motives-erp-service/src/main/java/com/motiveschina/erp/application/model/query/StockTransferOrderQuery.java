package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "库存v2调拨单查询条件")
public class StockTransferOrderQuery {

    @Schema(description = "调拨单编号")
    private String no;

    @Schema(description = "状态")
    private StockTransferOrderStatus status;
}
