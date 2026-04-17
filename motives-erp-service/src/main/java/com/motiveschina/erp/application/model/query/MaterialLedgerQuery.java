package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料台账查询条件")
public class MaterialLedgerQuery {

    @Schema(description = "产线ID")
    private Long productionScheduleId;

    @Schema(description = "物料ID")
    private Long materialId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "工厂ID")
    private Long factoryId;

    @Schema(description = "买方公司ID")
    private Long buyerId;

    @Schema(description = "是否国外公司")
    private Boolean isOverseas;
}