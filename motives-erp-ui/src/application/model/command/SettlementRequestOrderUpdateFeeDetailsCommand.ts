export interface SettlementRequestOrderUpdateFeeDetailsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderFeeDetailCommand>;
}