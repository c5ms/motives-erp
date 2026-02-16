package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "订单物料分用量明细")
public class BulkMaterialConsumptionDto {

    @Size(max = 50, message = "成衣尺码长度不能超过50个字符")
    @Schema(description = "成衣尺码")
    private String garmentSize;

    @Schema(description = "订料单耗")
    private BigDecimal orderConsumption;
}

