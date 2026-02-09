export default interface SettlementRequestOrderItemsCommand {
  settlementId: number;
  settlementOrderId: number;
  items: SettlementRequestOrderItemCommand[];
}

export interface SettlementRequestOrderItemCommand {
  id?: number;
  purchaseItemId?: number;
  productionItemId?: number;
  deliveryItemId?: number;
  bulkOrderId?: number;
  price: number;
  quantity: number;
  remark?: string;
}
