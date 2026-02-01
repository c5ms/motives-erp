package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.ProductionScheduleVo;
import com.motiveschina.erp.application.model.vo.BulkOrderVo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "加工合同项")
public class ProductionContractItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号")
    private Long version;

    @NotNull(message = "生产计划ID不能为空")
    @Schema(description = "生产计划ID")
    private Long scheduleId;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "加工单价")
    private BigDecimal unitPrice;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "总金额")
    private BigDecimal totalAmount;

    @Schema(description = "附加费用金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal extraAmount;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkOrderVo bulkOrder;

    @Schema(description = "生产计划信息", accessMode = Schema.AccessMode.READ_ONLY)
    private ProductionScheduleVo schedule;

    @Schema(description = "附加费用", accessMode = Schema.AccessMode.READ_ONLY)
    private List<ProductionContractItemFeeDto> fees;
}
