package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.production.schedule.ProductionScheduleStatus;
import com.motiveschina.erp.domain.core.model.CompleteStatus;
import com.motiveschina.erp.domain.core.model.Region;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "生产计划查询条件")
public class ProductionScheduleQuery {

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款式ID")
    private Long styleId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "订单编号")
    private String bulkOrderNo;

    @Schema(description = "PO 号")
    private String po;

    @Schema(description = "合同状态")
    private CompleteStatus contractStatus;

    @Schema(description = "排产状态")
    private ProductionScheduleStatus status;

    @Schema(description = "生产地域")
    private Region region;

    @Schema(description = "合同 ID")
    private Long contractId;
}
