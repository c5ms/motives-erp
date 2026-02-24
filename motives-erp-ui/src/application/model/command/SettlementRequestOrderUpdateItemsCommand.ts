export interface SettlementRequestOrderUpdateItemsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderItemCommand>;
}