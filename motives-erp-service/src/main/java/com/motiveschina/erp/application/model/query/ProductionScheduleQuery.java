package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.schedule.ProductionScheduleContractStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产计划查询条件")
public class ProductionScheduleQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "合同状态")
    private ProductionScheduleContractStatus contractStatus;

    @Schema(description = "合同ID")
    private Long contractId;
}
