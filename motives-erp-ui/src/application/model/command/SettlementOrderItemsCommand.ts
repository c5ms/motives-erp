export default interface SettlementOrderItemsCommand {
  settlementId: number;
  settlementOrderId: number;
  items: SettlementOrderItemCommand[];
}

export interface SettlementOrderItemCommand {
  id?: number;
  purchaseItemId?: number;
  productionItemId?: number;
  deliveryItemId?: number;
  bulkOrderId?: number;
  price: number;
  quantity: number;
  remark?: string;
}

