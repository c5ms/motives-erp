package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "归还样衣命令")
public class SampleGarmentBorrowGiveBackCommand {

    @NotNull(message = "借样单ID不能为空")
    @Schema(description = "借样单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowId;

    @NotNull(message = "归还明细不能为空")
    @Size(min = 1, message = "归还明细至少有一条")
    @Valid
    @Schema(description = "归还明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ItemGiveBack> items;

    @Schema(description = "归还备注")
    private String returnRemark;

    @Data
    @Schema(description = "归还明细命令")
    public static class ItemGiveBack {

        @NotNull(message = "明细ID不能为空")
        @Schema(description = "借样明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long itemId;

        @NotNull(message = "归还数量不能为空")
        @Schema(description = "归还数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer returnQty;

        @Schema(description = "本次归还备注")
        private String remark;
    }
}