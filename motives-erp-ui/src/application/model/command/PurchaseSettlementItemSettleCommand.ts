export interface PurchaseSettlementItemSettleCommand {
  settlementId: number;
  items: PurchaseSettlementItemSettleItem[];
}

export interface PurchaseSettlementItemSettleItem {
  materialBatchId: number;
  settledQty: number;
  settledUnitPrice: number;
  settlementRemark?: string;
}