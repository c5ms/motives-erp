export interface ProductionReportQuery {
  bulkOrderId?: number;
  orderId?: number;
  customerId?: number;
  reportDateFrom?: string;
  reportDateTo?: string;
  bulkOrderNo?: string;
  styleId?: number;
  factoryId?: number;
}
