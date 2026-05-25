package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "样衣入库单办结命令")
public class SampleGarmentInboundCompleteCommand {

    @NotNull(message = "入库单ID不能为空")
    @Schema(description = "入库单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @NotNull(message = "入库明细不能为空")
    @Size(min = 1, message = "入库明细至少有一条")
    @Schema(description = "入库明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Item> items;

    @Data
    @Schema(description = "入库明细项")
    public static class Item {

        @NotNull(message = "明细ID不能为空")
        @Schema(description = "明细ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long lineId;

        @Schema(description = "库位备注")
        private String locationRemark;
    }
}