export interface MaterialScheduleQuery {
  supplierId?: number;
  bulkOrderId?: number;
  bulkOrderNo?: string;
  status?: string;
  deliveryDateFrom?: string;
  deliveryDateTo?: string;
  hasContract?: boolean;
}
