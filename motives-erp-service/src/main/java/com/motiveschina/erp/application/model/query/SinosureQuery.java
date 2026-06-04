package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.shipment.sinosure.SinosureStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出口险单据查询条件")
public class SinosureQuery {

    @Schema(description = "单号（模糊）")
    private String no;

    @Schema(description = "保单编号（模糊）")
    private String policyNo;

    @Schema(description = "状态")
    private SinosureStatus status;

    @Schema(description = "船期离港开始时间-开始日期")
    private LocalDate departureDateFrom;

    @Schema(description = "船期离港开始时间-结束日期")
    private LocalDate departureDateTo;

    @Schema(description = "船期离港结束时间-开始日期")
    private LocalDate departureDateFromFrom;

    @Schema(description = "船期离港结束时间-结束日期")
    private LocalDate departureDateFromTo;
}