package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.order.SalesOrderStatus;
import com.motiveschina.erp.domain.order.SalesOrderType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "销售订单查询条件")
public class SalesOrderQuery {

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "客户单号")
    private String customerOrderNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "订单类型")
    private SalesOrderType orderType;

    @Schema(description = "订单状态")
    private SalesOrderStatus status;
}

