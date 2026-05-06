import type { PaymentRequestDto } from '@/application/model/dto/PaymentRequestDto.ts';

export interface PaymentRequestContractAdvanceGroupDto {
  contractId?: number;
  contractNo?: string;
  settlementTotalAmount?: number;
  eligiblePrepaymentTotalAmount?: number;
  expectedOffsetTotalAmount?: number;
  contractAdvanceOffsetTotalAmount?: number;
  contractSettlementOffsetTotalAmount?: number;
  eligibleAdvances?: Array<PaymentRequestDto>;
}
