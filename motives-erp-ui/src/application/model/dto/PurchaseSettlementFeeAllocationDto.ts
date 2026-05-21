export interface PurchaseSettlementFeeAllocationDto {
  id?: number;
  purchaseSettlementId?: number;
  materialBatchId?: number;
  otherFeeId?: number;
  amount?: number;
  remark?: string;
}
