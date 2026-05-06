package com.motiveschina.erp.application.model.command;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "添加备料物料批次命令")
public class MaterialPrepareBatchAddCommand {

    @NotNull(message = "收料单ID不能为空")
    @Schema(description = "收料单ID")
    private Long receiptId;

    @NotNull(message = "采购单条目ID不能为空")
    @Schema(description = "采购单条目ID")
    private Long purchaseOrderEntryId;

    @NotNull(message = "收料工厂ID不能为空")
    @Schema(description = "收料工厂ID")
    private Long factoryId;

    @NotNull(message = "收料数量不能为空")
    @DecimalMin(value = "0.01", message = "收料数量必须大于0")
    @Schema(description = "收料数量")
    private BigDecimal receiveQty;
}
