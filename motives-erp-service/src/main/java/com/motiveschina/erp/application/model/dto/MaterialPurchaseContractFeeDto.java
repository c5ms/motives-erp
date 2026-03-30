package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "合同附加费用")
public class MaterialPurchaseContractFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "费用类型")
    @NotBlank
    private String feeType;

    @Schema(description = "费用金额")
    @NotNull
    private BigDecimal amount;

    @Schema(description = "是否已结算")
    private Boolean isSettled;

    @Schema(description = "备注")
    private String remark;
}