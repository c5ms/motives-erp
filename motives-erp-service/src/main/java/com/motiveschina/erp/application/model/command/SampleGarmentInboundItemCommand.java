package com.motiveschina.erp.application.model.command;

import com.motiveschina.erp.domain.inventory.sample.SampleGarmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "样衣入库明细保存命令")
public class SampleGarmentInboundItemCommand {

    @Schema(description = "ID（更新时必填）")
    private Long id;

    @Schema(description = "款号ID")
    private Long styleId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "颜色")
    private String color;

    @Schema(description = "尺码")
    private String size;

    @Schema(description = "数量")
    private Integer qty;

    @Schema(description = "样衣类型")
    private SampleGarmentType sampleGarmentType;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "成分描述")
    private String composition;
}