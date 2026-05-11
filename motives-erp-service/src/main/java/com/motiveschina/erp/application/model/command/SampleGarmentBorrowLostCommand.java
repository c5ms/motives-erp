package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "确认丢失命令")
public class SampleGarmentBorrowLostCommand {

    @NotNull(message = "借样单ID不能为空")
    @Schema(description = "借样单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowId;

    @NotNull(message = "丢失明细不能为空")
    @Size(min = 1, message = "丢失明细至少有一条")
    @Valid
    @Schema(description = "丢失明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ItemLost> items;

    @Data
    @Schema(description = "丢失明细命令")
    public static class ItemLost {

        @NotNull(message = "明细ID不能为空")
        @Schema(description = "借样明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long itemId;

        @NotNull(message = "丢失数量不能为空")
        @Schema(description = "丢失数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer lostQty;

        @Schema(description = "本次丢失备注")
        private String remark;
    }
}