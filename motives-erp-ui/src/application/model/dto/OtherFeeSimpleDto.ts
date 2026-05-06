export interface OtherFeeSimpleDto {
  id?: number;
  no?: string;
  feeType?: string;
  amount?: number;
  currency?: string;
  amountUsd?: number;
  payerCompanyId?: number;
  payerCompanyName?: string;
  payeeType?: string;
  payeeId?: number;
  payeeName?: string;
  remark?: string;
}
