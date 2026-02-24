export interface PurchaseSettlementOtherFeeDto {
  id?: number;
  settlementId?: number;
  feeType?: string;
  amount?: number;
  otherFeeDesc?: string;
  bulkOrderNo?: string;
}