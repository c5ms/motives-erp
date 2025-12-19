package com.motiveschina.erp.develop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建测试报价单")
public class CreateTestQuotationDto {

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", required = true)
    private Long customerId;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号", required = true)
    private String styleNo;

    @Size(max = 50, message = "季节长度不能超过50个字符")
    @Schema(description = "季节")
    private String season;

    @Size(max = 100, message = "品名长度不能超过100个字符")
    @Schema(description = "品名")
    private String productName;

    @Size(max = 500, message = "附件长度不能超过500个字符")
    @Schema(description = "附件")
    private String attachment;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报价轮数")
    private Integer quotationRound;

    @Valid
    @Schema(description = "报价项列表")
    private List<CreateTestQuotationItemDto> items;
}
