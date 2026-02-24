package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "打样条目简单信息")
public class SampleOrderItemVo {

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "数量")
    private Integer quantity;

    @Schema(description = "描述")
    private String description;
}
