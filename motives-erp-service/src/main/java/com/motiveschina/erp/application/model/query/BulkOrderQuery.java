package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.order.BulkOrderStatus;
import com.motiveschina.erp.domain.order.BulkOrderType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "大货订单查询条件")
public class BulkOrderQuery {

    @Schema(description = "订单编号")
    private String no;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "客户单号")
    private String customerOrderNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "订单类型")
    private BulkOrderType orderType;

    @Schema(description = "订单状态")
    private BulkOrderStatus status;
}

