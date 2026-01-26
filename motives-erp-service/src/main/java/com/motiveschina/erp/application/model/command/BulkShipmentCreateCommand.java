package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "创建出货单指令")
public class BulkShipmentCreateCommand {

    @NotNull(message = "生产排产ID不能为空")
    @Schema(description = "生产排产ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productionScheduleId;

    @NotNull(message = "出运项目列表不能为空")
    @Size(min = 1, message = "出运项目列表至少包含一个项目")
    @Valid
    @Schema(description = "出运项目列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Item> items;

    @Data
    @Schema(description = "出运项目")
    public static class Item {
        @NotBlank(message = "尺码不能为空")
        @Schema(description = "尺码", requiredMode = Schema.RequiredMode.REQUIRED)
        private String size;

        @NotNull(message = "数量不能为空")
        @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer quantity;

        @Schema(description = "备注")
        private String remark;
    }
}
