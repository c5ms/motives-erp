package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "报关受理费用")
public class CusExpDecFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "报关单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long cusExpDecId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "预计金额")
    private BigDecimal expectedAmount;

    @Schema(description = "实际金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal actualAmount;

    @Schema(description = "备注")
    private String remark;
}
