package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单物料分用量明细")
public class SalesOrderMaterialConsumptionDto {

    @Size(max = 50, message = "成衣尺码长度不能超过50个字符")
    @Schema(description = "成衣尺码")
    private String garmentSize;

    @Size(max = 50, message = "物料用量长度不能超过50个字符")
    @Schema(description = "物料用量")
    private BigDecimal materialConsumption;
}

