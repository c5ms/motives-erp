package com.motiveschina.erp.develop.dto;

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
@Schema(description = "创建测试报价单项")
public class CreateTestQuotationItemDto {

    @NotBlank(message = "颜色不能为空")
    @Size(max = 100, message = "颜色长度不能超过100个字符")
    @Schema(description = "颜色", required = true)
    private String color;

    @NotNull(message = "数量不能为空")
    @Schema(description = "数量", required = true)
    private Integer qty;

    @NotNull(message = "单件成本不能为空")
    @Schema(description = "单件成本", required = true)
    private BigDecimal unitCost;

    @NotNull(message = "单件报价不能为空")
    @Schema(description = "单件报价", required = true)
    private BigDecimal unitPrice;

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
