package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "大货订单-面辅料采购费用（按订单维度）")
public class MaterialPurchaseFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "大货订单ID")
    private Long bulkOrderId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用金额")
    private BigDecimal amount;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "备注")
    private String remark;
}
