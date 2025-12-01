package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单物料分色明细")
public class SalesOrderMaterialColorDto {

    @Size(max = 50, message = "成衣颜色长度不能超过50个字符")
    @Schema(description = "成衣颜色")
    private String garmentColor;

    @Size(max = 50, message = "物料颜色长度不能超过50个字符")
    @Schema(description = "物料颜色")
    private String materialColor;
}

