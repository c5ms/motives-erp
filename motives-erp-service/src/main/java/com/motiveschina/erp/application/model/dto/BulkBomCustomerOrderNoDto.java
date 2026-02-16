package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "物料清单客户订单号")
public class BulkBomCustomerOrderNoDto {

    @Schema(description = "客户订单号")
    private String customerOrderNo;

    @Schema(description = "数量")
    private Integer quantity;
}
