package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.application.model.vo.SalesOrderVo;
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
@Schema(description = "采购其他费用")
public class PurchaseOtherFeeDto {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;

    @Schema(description = "销售订单ID")
    @NotNull
    private Long salesOrderId;

    @Schema(description = "采购合同ID")
    private Long purchaseContractId;

    @Schema(description = "费用类型")
    private String feeType;

    @Schema(description = "其他费用")
    @NotNull
    private BigDecimal otherFee;

    @Schema(description = "费用说明")
    private String otherFeeDesc;

    @Schema(description = "订单编号", accessMode = Schema.AccessMode.READ_ONLY)
    private String salesOrderNo;

    @Schema(description = "订单信息", accessMode = Schema.AccessMode.READ_ONLY)
    private SalesOrderVo salesOrder;
}

