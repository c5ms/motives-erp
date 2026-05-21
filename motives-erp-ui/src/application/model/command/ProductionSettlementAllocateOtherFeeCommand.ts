export interface ProductionSettlementAllocateOtherFeeCommand {
  settlementId?: number;
  otherFeeId?: number;
  items?: Array<Item>;
}

export interface Item {
  shipmentId?: number;
  amount?: number;
  remark?: string;
}
