package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "出口险单据保存命令")
public class SinosureCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Size(max = 100, message = "保单编号长度不能超过100个字符")
    @Schema(description = "保单编号")
    private String policyNo;

    @Schema(description = "船期离港开始时间")
    private LocalDate departureDateFrom;

    @Schema(description = "船期离港结束时间")
    private LocalDate departureDateTo;
}