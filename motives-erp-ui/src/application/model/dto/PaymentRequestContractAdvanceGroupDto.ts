import type { PaymentRequestDto } from './PaymentRequestDto';

export interface PaymentRequestContractAdvanceGroupDto {
  contractId?: number;
  contractNo?: string;
  settlementTotalAmount?: number;
  /** 本合同已付款预付款单金额合计 */
  eligiblePrepaymentTotalAmount?: number;
  /** 规则要求的本单应抵扣合计 */
  expectedOffsetTotalAmount?: number;
  /** 本合同已保存预付款抵扣合计（advance_offset 汇总） */
  contractAdvanceOffsetTotalAmount?: number;
  /** 本合同各结算单已保存抵扣分摊合计 */
  contractSettlementOffsetTotalAmount?: number;
  eligibleAdvances?: PaymentRequestDto[];
}
