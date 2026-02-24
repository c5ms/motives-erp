export interface SettlementRequestOrderUpdateFeeDetailsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderFeeDetailCommand>;
  id?: number;
  settlementOrderItemId?: number;
  bulkOrderId?: number;
  name?: string;
  type?: string;
  fee?: number;
  remark?: string;
}