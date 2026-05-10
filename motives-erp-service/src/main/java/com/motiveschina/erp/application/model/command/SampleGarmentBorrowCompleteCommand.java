package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "办结借样单命令")
public class SampleGarmentBorrowCompleteCommand {

    @NotNull(message = "借样单ID不能为空")
    @Schema(description = "借样单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowId;

    @NotNull(message = "办结明细不能为空")
    @Size(min = 1, message = "办结明细至少有一条")
    @Valid
    @Schema(description = "办结明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ItemCompleteCommand> items;

    @Data
    @Schema(description = "办结明细命令")
    public static class ItemCompleteCommand {

        @NotNull(message = "明细ID不能为空")
        @Schema(description = "明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long itemId;

        @Schema(description = "物流单号")
        private String trackingNumber;
    }
}