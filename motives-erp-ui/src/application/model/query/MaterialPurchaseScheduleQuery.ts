export interface MaterialPurchaseScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
  styleId?: number;
}
