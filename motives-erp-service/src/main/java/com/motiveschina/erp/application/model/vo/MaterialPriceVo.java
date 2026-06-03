package com.motiveschina.erp.application.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "物料价格简单信息")
public class MaterialPriceVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "价格类型")
    private String priceType;

    @Schema(description = "价格类型标签")
    private String priceTypeLabel;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户简称")
    private String customerShortName;

    @Schema(description = "含税单价")
    private BigDecimal price;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "状态")
    private String status;
}