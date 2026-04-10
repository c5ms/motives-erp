package com.motiveschina.erp.application.model.dto;

import com.motiveschina.erp.domain.shared.no.OrderNo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "付款申请-按合同的预付款抵扣分组")
public class PaymentRequestContractAdvanceGroupDto {

    @Schema(description = "合同ID")
    private Long contractId;

    @Schema(description = "合同编号")
    private OrderNo contractNo;

    @Schema(description = "本合同下关联结算单金额合计")
    private BigDecimal settlementTotalAmount;

    @Schema(description = "本合同下用于规则的预付池：各已付款预付款 ledger 剩余 + 本结算付款申请上对该预付款的抵扣（避免保存抵扣后 ledger 已扣本单导致池为 0）")
    private BigDecimal eligiblePrepaymentTotalAmount;

    @Schema(description = "应抵扣：本合同关联结算金额合计与「本合同可抵预付总量」（各预付款单剩余可抵扣之和）的较小值，即本合同下最多可抵扣预付的金额")
    private BigDecimal expectedOffsetTotalAmount;

    @Schema(description = "本合同已保存预付款抵扣合计（payment_request_advance_offset 按合同汇总）")
    private BigDecimal contractAdvanceOffsetTotalAmount;

    @Schema(description = "本合同下各结算单已保存抵扣分摊合计（与保存抵扣后 settlement_offset 一致）")
    private BigDecimal contractSettlementOffsetTotalAmount;

    @Schema(description = "本合同下可抵扣的已付款预付款申请")
    private List<PaymentRequestDto> eligibleAdvances;
}
