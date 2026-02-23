package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "打样报产")
public class SampleProductionReportDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "排产ID")
    private Long sampleProductionScheduleId;

    @Schema(description = "报产日期")
    private LocalDate reportDate;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "备注")
    private String remark;
}
