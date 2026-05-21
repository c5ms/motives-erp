export interface PurchaseSettlementAllocateOtherFeeCommand {
  settlementId?: number;
  otherFeeId?: number;
  items?: Array<Item>;
}

export interface Item {
  materialBatchId?: number;
  amount?: number;
  remark?: string;
}
