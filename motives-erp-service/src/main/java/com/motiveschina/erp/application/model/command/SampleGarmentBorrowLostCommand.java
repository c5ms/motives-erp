package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "确认丢失命令")
public class SampleGarmentBorrowLostCommand {

    @NotNull(message = "借样单ID不能为空")
    @Schema(description = "借样单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowId;

    @NotNull(message = "丢失数量不能为空")
    @Schema(description = "丢失数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer lostQty;

    @Schema(description = "丢失备注")
    private String lostRemark;
}