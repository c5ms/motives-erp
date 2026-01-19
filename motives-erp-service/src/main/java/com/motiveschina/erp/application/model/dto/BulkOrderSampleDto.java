package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItemType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "大货订单样品明细")
public class BulkOrderSampleDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "产品类型")
    private BulkOrderItemType type;

    @Schema(description = "样品类型")
    private String name;

    @Schema(description = "交付时间")
    private LocalDate deliveryTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "数量")
    private Integer originalQuantity;

    @Schema(description = "是否收费")
    private Boolean isCharge;
}


