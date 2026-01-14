package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量创建物料满足计划命令")
public class BatchCreateMaterialScheduleCommand {

    @NotEmpty(message = "满足计划列表不能为空")
    @Schema(description = "满足计划列表")
    @Valid
    private List<MaterialScheduleItem> items;

    @Data
    @Schema(description = "物料满足计划项")
    public static class MaterialScheduleItem {

        @Schema(description = "物料需求计划ID", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long planId;

        @Schema(description = "满足数量", requiredMode = Schema.RequiredMode.REQUIRED)
        private java.math.BigDecimal quantity;

        @Schema(description = "单价")
        private java.math.BigDecimal unitPrice;

        @Schema(description = "交期")
        private java.time.LocalDate deliveryDate;

        @Schema(description = "单价币种")
        private String currency;

        @Schema(description = "备注")
        private String remark;
    }
}

