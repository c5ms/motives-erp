package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.bulk.order.BulkOrderStatus;
import com.motiveschina.erp.domain.shared.model.CompleteStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "大货订单查询条件")
@Data
public class BulkOrderQuery {

    @Schema(description = "订单编号")
    private String no;

    @Schema(description = "PO 号")
    private String po;

    @Schema(description = "客户 ID")
    private Long customerId;

    @Schema(description = "订单状态")
    private BulkOrderStatus status;

    @Schema(description = "款式 ID")
    private Long styleId;

    @Schema(description = "工厂 ID")
    private Long factoryId;

    @Schema(description = "排产完成状态")
    private CompleteStatus scheduleStatus;

    @Schema(description = "生产完成状态")
    private CompleteStatus productionStatus;
}

