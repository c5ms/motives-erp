export interface MaterialPurchaseSettlementFeeDto {
  id?: number;
  settlementId?: number;
  receiptId?: number;
  itemId?: number;
  feeType?: string;
  amount?: number;
  remark?: string;
}
