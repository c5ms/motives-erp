package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "出货单实际税金批量更新命令")
public class ShipmentAmountBatchUpdateCommand {

    @Valid
    @NotEmpty(message = "更新列表不能为空")
    @Schema(description = "更新列表")
    private List<Item> items = new ArrayList<>();

    @Data
    @Schema(description = "单个出货单实际税金更新")
    public static class Item {

        @NotNull(message = "出货单ID不能为空")
        @Schema(description = "出货单ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long shipmentId;

        @NotNull(message = "实际税金不能为空")
        @Schema(description = "实际税金", requiredMode = Schema.RequiredMode.REQUIRED)
        private BigDecimal amount;
    }
}