export interface SettlementRequestOrderFeeDetailCommand {
  id?: number;
  settlementOrderItemId?: number;
  bulkOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}

export default interface SettlementRequestOrderFeeDetailsCommand {
  settlementId: number;
  settlementOrderId: number;
  items: SettlementRequestOrderFeeDetailCommand[];
}
