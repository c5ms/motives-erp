package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "销售订单明细")
public class SalesOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @NotBlank(message = "大货颜色不能为空")
    @Size(max = 50, message = "大货颜色长度不能超过50个字符")
    @Schema(description = "大货颜色")
    private String color;

    @NotBlank(message = "外文颜色不能为空")
    @Size(max = 50, message = "外文颜色长度不能超过50个字符")
    @Schema(description = "外文颜色")
    private String colorEn;

    @NotBlank(message = "色号不能为空")
    @Size(max = 50, message = "色号长度不能超过50个字符")
    @Schema(description = "色号")
    private String colorCode;

    @NotBlank(message = "尺码不能为空")
    @Size(max = 50, message = "尺码长度不能超过50个字符")
    @Schema(description = "尺码")
    private String size;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    private Integer quantity;
}

