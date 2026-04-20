export interface MaterialPurchaseScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  styleId?: number;
  purchasePositionId?: number;
  purchasePositionIds?: number[];
}
