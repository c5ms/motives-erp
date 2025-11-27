package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.order.SalesOrderExecutionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单执行计划查询条件")
public class SalesOrderExecutionQuery {

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "状态")
    private SalesOrderExecutionStatus status;
}

