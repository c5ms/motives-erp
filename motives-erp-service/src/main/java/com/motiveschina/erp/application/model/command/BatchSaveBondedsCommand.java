package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "批量保存保税物料分配命令")
public class BatchSaveBondedsCommand {

    @Schema(description = "进口单ID", required = true)
    private Long importOrderId;

    @Schema(description = "保税物料列表")
    private List<Item> items;

    @Data
    @Schema(description = "保税物料项")
    public static class Item {
        @Schema(description = "物料进口ID", required = true)
        private Long materialImportId;

        @Schema(description = "保税物料ID（null=新增, 有值=编辑）")
        private Long bondedId;

        @Schema(description = "电子手册ID", required = true)
        private Long emlHeadId;

        @Schema(description = "手册项号", required = true)
        private Integer emlImgNo;

        @Schema(description = "保税数量", required = true)
        private BigDecimal bondedQty;
    }
}
