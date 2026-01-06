package com.motiveschina.erp.application.model.vo;

import com.motiveschina.erp.domain.purchase.PurchaseContractStatus;
import com.motiveschina.erp.domain.shared.no.No;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "采购合同简单信息")
public class PurchaseContractVo {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "合同编号")
    private No no;

    @Schema(description = "合同状态")
    private PurchaseContractStatus status;

    @Schema(description = "含税总金额", accessMode = Schema.AccessMode.READ_ONLY)
    private BigDecimal totalAmountWithTax;
}

