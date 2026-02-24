package com.motiveschina.erp.application.model.query;

import com.motiveschina.erp.domain.inventory.InventoryCollateOrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "库存盘点单查询条件")
public class InventoryCollateOrderQuery {
    @Schema(description = "盘点单号")
    private String no;

    @Schema(description = "状态")
    private InventoryCollateOrderStatus status;

    @Schema(description = "计划开始日期起")
    private LocalDate planStartDateFrom;

    @Schema(description = "计划开始日期止")
    private LocalDate planStartDateTo;
}
