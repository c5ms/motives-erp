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
@Schema(description = "订单物料分码明细")
public class SalesOrderMaterialSizeDto {

    @Size(max = 50, message = "成衣尺码长度不能超过50个字符")
    @Schema(description = "成衣尺码")
    private String garmentSize;

    @Size(max = 50, message = "物料尺码长度不能超过50个字符")
    @Schema(description = "物料尺码")
    private String materialSize;
}

