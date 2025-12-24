export default interface PurchaseSettlementOtherFeeDto {
  id?: number;
  settlementId?: number;
  feeType?: string;
  amount?: number | null;
  otherFeeDesc?: string;
}


