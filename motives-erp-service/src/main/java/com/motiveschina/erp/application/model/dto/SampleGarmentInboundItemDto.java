package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.dto.CustomerDto;
import com.motiveschina.erp.domain.inventory.sample.SampleGarmentType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "样衣入库明细")
public class SampleGarmentInboundItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "款号ID")
    private Long styleId;

    @Schema(description = "款号信息", accessMode = Schema.AccessMode.READ_ONLY)
    private StyleDto style;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户信息", accessMode = Schema.AccessMode.READ_ONLY)
    private CustomerDto customer;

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

    @Schema(description = "存放位置说明（办结时填写）")
    private String locationRemark;
}