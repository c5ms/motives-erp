package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.develop.production.SampleProductionScheduleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "打样排产查询条件")
public class SampleProductionScheduleQuery {

    @Schema(description = "加工厂ID")
    private Long factoryId;

    @Schema(description = "打样单号")
    private String no;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "款号")
    private String styleNo;

    @Schema(description = "状态")
    private SampleProductionScheduleStatus status;
}
