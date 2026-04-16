export interface MaterialPurchaseScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  styleId?: number;
  purchaseRoleId?: number;
  purchaseRoleIds?: number[];
}