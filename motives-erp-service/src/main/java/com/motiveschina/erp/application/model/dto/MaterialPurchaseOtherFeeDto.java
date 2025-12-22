package com.motiveschina.erp.application.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物料采购其他费用")
public class MaterialPurchaseOtherFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "销售订单ID")
    @NotNull
    private Long salesOrderId;

    @Schema(description = "物料采购单ID")
    private Long materialPurchaseOrderId;

    @Schema(description = "物料采购合同ID")
    private Long materialPurchaseContractId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "其他费用")
    @NotNull
    private BigDecimal otherFee;

    @Schema(description = "费用说明")
    private String otherFeeDesc;

    @Schema(description = "状态", accessMode = Schema.AccessMode.READ_ONLY)
    private String status;

    @Schema(description = "订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String salesOrderNo;
}

