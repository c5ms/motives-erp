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
@Schema(description = "更新物料批次命令")
public class MaterialBatchUpdateCommand {

    @NotNull(message = "收料单ID不能为空")
    @Schema(description = "收料单ID")
    private Long receiptId;

    @Valid
    @NotEmpty(message = "批次列表不能为空")
    @Schema(description = "批次列表")
    private List<BatchItem> items = new ArrayList<>();

    @Data
    @Schema(description = "批次项")
    public static class BatchItem {

        @NotNull(message = "批次ID不能为空")
        @Schema(description = "批次ID")
        private Long id;

        @Schema(description = "预计数量")
        private BigDecimal expectedQty;

        @Schema(description = "发料数量")
        private BigDecimal dispatchQty;

        @Schema(description = "入库数量")
        private BigDecimal receiveQty;

        @Schema(description = "备注")
        private String remark;
    }
}
