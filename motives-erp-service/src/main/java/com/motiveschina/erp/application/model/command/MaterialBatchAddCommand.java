package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "添加大货物料批次命令")
public class MaterialBatchAddCommand {

    @NotNull(message = "收料单ID不能为空")
    @Schema(description = "收料单ID")
    private Long receiptId;

    @NotNull(message = "采购单条目ID不能为空")
    @Schema(description = "采购单条目ID")
    private Long purchaseOrderEntryId;

    @Valid
    @NotEmpty(message = "批次列表不能为空")
    @Schema(description = "批次列表")
    private List<BatchItem> items = new ArrayList<>();

    @Data
    @Schema(description = "批次项")
    public static class BatchItem {

        @NotNull(message = "产线物料需求ID不能为空")
        @Schema(description = "产线物料需求ID")
        private Long productionMaterialRequestId;

        @NotNull(message = "预计数量不能为空")
        @DecimalMin(value = "0.01", message = "预计数量必须大于0")
        @Schema(description = "预计数量")
        private BigDecimal expectedQty;
    }
}
