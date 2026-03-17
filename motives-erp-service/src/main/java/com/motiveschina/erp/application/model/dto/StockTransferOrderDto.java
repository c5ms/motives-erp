package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.FactoryVo;
import com.motiveschina.erp.domain.inventory.transfer.StockTransferOrderStatus;
import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "库存v2调拨单")
public class StockTransferOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "调拨单编号")
    private OrderNo no;

    @Schema(description = "调出工厂ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long originalFactoryId;

    @Schema(description = "调出工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo originalFactory;

    @Schema(description = "调入工厂ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long receiveFactoryId;

    @Schema(description = "调入工厂", accessMode = Schema.AccessMode.READ_ONLY)
    private FactoryVo receiveFactory;

    @Schema(description = "状态")
    private StockTransferOrderStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
