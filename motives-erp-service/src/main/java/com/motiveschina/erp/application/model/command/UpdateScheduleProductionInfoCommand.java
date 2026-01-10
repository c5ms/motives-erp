package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "更新排产生产信息命令")
public class UpdateScheduleProductionInfoCommand {

    @Schema(description = "实际裁剪日")
    private LocalDate actualCuttingDate;

    @Schema(description = "齐料日")
    private LocalDate materialReadyDate;

    @Schema(description = "放料日")
    private LocalDate materialReleaseDate;

    @Schema(description = "投产日")
    private LocalDate productionStartDate;

    @Schema(description = "首周日产能")
    private Integer firstWeekCapacity;

    @Schema(description = "次周日产能")
    private Integer secondWeekCapacity;
}
