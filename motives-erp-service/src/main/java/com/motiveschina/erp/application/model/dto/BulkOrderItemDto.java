package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.bulk.order.BulkOrderItemType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@Schema(description = "大货订单明细")
public class BulkOrderItemDto {

    @Schema(description = "ID")
    private Long id;

    @NotNull(message = "产品类型不能为空")
    @Schema(description = "产品类型")
    private BulkOrderItemType type;

    @NotBlank(message = "大货颜色不能为空")
    @Size(max = 50, message = "大货颜色长度不能超过50个字符")
    @Schema(description = "大货颜色")
    private String color;

    @Size(max = 50, message = "外文颜色长度不能超过50个字符")
    @Schema(description = "外文颜色")
    private String colorEn;

    @Size(max = 50, message = "色号长度不能超过50个字符")
    @Schema(description = "色号")
    private String colorCode;

    @NotBlank(message = "尺码不能为空")
    @Size(max = 50, message = "尺码长度不能超过50个字符")
    @Schema(description = "尺码")
    private String size;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量")
    private Integer originalQuantity;

    @Schema(description = "加裁数量")
    private Integer cuttingQuantity;

    @Schema(description = "加裁率(%)")
    private BigDecimal cuttingRate;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Size(max = 100, message = "备注长度不能超过100个字符")
    @Schema(description = "备注")
    private String remark;
}

