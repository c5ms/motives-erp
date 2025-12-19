package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "排产计划查询条件")
public class ProductionScheduleQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "销售订单ID")
    private Long salesOrderId;

    @Schema(description = "是否已签合同")
    private Boolean contracted;

    @Schema(description = "合同ID")
    private Long contractId;
}
