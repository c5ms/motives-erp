package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "采购合同项附加费用")
public class MaterialPurchaseFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createAt;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateAt;

    @Schema(description = "大货订单ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long bulkOrderId;

    @Schema(description = "采购合同ID", accessMode = Schema.AccessMode.READ_ONLY)
    private Long purchaseContractId;

    @Schema(description = "采购合同号", accessMode = Schema.AccessMode.READ_ONLY)
    private String purchaseContractNo;

    @Schema(description = "采购计划ID")
    private Long purchaseId;

    @Schema(description = "币种", accessMode = Schema.AccessMode.READ_ONLY)
    private String currency;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;


}

