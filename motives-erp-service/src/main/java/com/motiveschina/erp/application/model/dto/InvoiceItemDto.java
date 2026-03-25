package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "发票明细行")
public class InvoiceItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "商品/服务名称")
    private String name;

    @Schema(description = "规格型号")
    private String size;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "数量")
    private BigDecimal number;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "单价文本（保留后端小数位）", accessMode = Schema.AccessMode.READ_ONLY)
    private String priceText;

    @Schema(description = "金额（不含税）")
    private BigDecimal amount;

    @Schema(description = "税率(%)")
    private BigDecimal rate;

    @Schema(description = "税额")
    private BigDecimal tax;

    @Schema(description = "数量余量")
    private BigDecimal surplusQty;

    @Schema(description = "金额余量")
    private BigDecimal surplusAmount;
}
