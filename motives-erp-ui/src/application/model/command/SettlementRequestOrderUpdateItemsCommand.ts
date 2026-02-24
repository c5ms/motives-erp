export interface SettlementRequestOrderUpdateItemsCommand {
  settlementId?: number;
  settlementOrderId?: number;
  items?: Array<SettlementRequestOrderItemCommand>;
  id?: number;
  purchaseItemId?: number;
  productionItemId?: number;
  deliveryItemId?: number;
  bulkOrderId?: number;
  price?: number;
  quantity?: number;
  remark?: string;
}