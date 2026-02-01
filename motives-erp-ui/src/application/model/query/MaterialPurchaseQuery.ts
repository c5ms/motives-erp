export interface MaterialPurchaseQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
}
