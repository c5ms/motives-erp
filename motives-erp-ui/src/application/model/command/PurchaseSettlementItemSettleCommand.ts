export interface PurchaseSettlementItemSettleCommand {
  settlementId?: number;
  items?: Array<Item>;
}

export interface Item {
  materialBatchId?: number;
  settledQty?: number;
  settledUnitPrice?: number;
  settlementRemark?: string;
}
