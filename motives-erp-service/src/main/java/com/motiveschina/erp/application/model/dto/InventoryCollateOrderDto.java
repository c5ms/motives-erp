package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.inventory.InventoryCollateOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "库存盘点单")
public class InventoryCollateOrderDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "盘点单号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @Schema(description = "计划开始日期")
    private LocalDate planStartDate;

    @Schema(description = "计划结束日期")
    private LocalDate planEndDate;

    @Schema(description = "实际完成日期", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDate actualEndDate;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private InventoryCollateOrderStatus status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "盘点明细列表")
    private List<InventoryCollateOrderItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}
