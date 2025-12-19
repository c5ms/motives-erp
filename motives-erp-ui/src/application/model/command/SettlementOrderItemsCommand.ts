export default interface SettlementOrderItemsCommand {
  settlementId: number;
  settlementOrderId: number;
  items: SettlementOrderItemCommand[];
}

export interface SettlementOrderItemCommand {
  id?: number;
  purchaseOrderItemId: number;
  salesOrderId?: number;
  price: number;
  quantity: number;
  remark?: string;
}

