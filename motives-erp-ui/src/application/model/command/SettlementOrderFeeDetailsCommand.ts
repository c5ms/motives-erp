export interface SettlementOrderFeeDetailCommand {
  id?: number;
  settlementOrderItemId?: number;
  salesOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}

export default interface SettlementOrderFeeDetailsCommand {
  settlementId: number;
  settlementOrderId: number;
  items: SettlementOrderFeeDetailCommand[];
}
