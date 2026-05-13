export interface PurchaseSettlementFeeDto {
  id?: number;
  purchaseSettlementId?: number;
  materialReceiptId?: number;
  itemId?: number;
  feeType?: string;
  amount?: number;
  otherFeeId?: number;
  remark?: string;
}
