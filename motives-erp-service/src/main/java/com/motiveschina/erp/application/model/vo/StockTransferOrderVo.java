package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "调拨单简单信息")
public class StockTransferOrderVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "调拨单号")
    private String no;

    @Schema(description = "状态")
    private StockTransferOrderStatus status;

    @Schema(description = "调出工厂")
    private FactoryVo originalFactory;

    @Schema(description = "调入工厂")
    private FactoryVo receiveFactory;
}