package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.plan.material.MaterialFulfillmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料满足")
public class MaterialFulfillmentDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "物料需求ID")
    private Long requirementId;

    @NotNull(message = "满足类型不能为空")
    @Schema(description = "满足类型")
    private MaterialFulfillmentType type;

    @Schema(description = "采购订单ID")
    private Long purchaseOrderId;

    @Schema(description = "采购订单项ID")
    private Long purchaseItemId;

    @Schema(description = "调拨订单ID")
    private Long transferOrderId;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    private BigDecimal qty;
}

