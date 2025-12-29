package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.shared.no.No;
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
@Schema(description = "报价单项")
public class BulkQuotationItemDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    private Long quotationId;

    @Size(max = 50, message = "报价编号长度不能超过50个字符")
    @Schema(description = "报价编号")
    private No no;

    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色")
    private String color;

    @Schema(description = "数量")
    private Integer qty;

    @Schema(description = "单件成本")
    private BigDecimal unitCost;

    @Schema(description = "单件报价")
    private BigDecimal unitPrice;

    @Schema(description = "GP", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal gp;

    @Size(max = 50, message = "币种长度不能超过50个字符")
    @Schema(description = "币种")
    private String currency;

    @Schema(description = "是否返单")
    private Boolean isReturn;

    @Size(max = 500, message = "价格条款长度不能超过500个字符")
    @Schema(description = "价格条款")
    private String incoterms;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;
}

