export interface MaterialPurchaseContractFeeDto {
  id?: number;
  contractId?: number;
  feeType?: string;
  amount?: number;
  isSettled?: boolean;
  remark?: string;
}
