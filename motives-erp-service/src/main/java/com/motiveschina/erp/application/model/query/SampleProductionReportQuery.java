package com.motiveschina.erp.application.model.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "打样报产查询条件")
public class SampleProductionReportQuery {

    @Schema(description = "排产ID")
    private Long sampleProductionScheduleId;
}
