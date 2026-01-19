package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.bulk.quotation.BulkQuotationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "报价单")
public class BulkQuotationDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String no;

    @NotNull(message = "客户不能为空")
    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称", accessMode = Schema.AccessMode.READ_ONLY)
    private String customerName;

    @Size(max = 50, message = "季节长度不能超过50个字符")
    @Schema(description = "季节")
    private String season;

    @NotBlank(message = "款号不能为空")
    @Size(max = 50, message = "款号长度不能超过50个字符")
    @Schema(description = "款号")
    private String styleNo;

    @Size(max = 100, message = "品名长度不能超过100个字符")
    @Schema(description = "品名")
    private String productName;

    @Size(max = 500, message = "附件长度不能超过500个字符")
    @Schema(description = "附件")
    private String attachment;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报价轮数", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer quotationRound;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private BulkQuotationStatus status;

    @Schema(description = "报价项列表")
    private List<BulkQuotationItemDto> items;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;
}

