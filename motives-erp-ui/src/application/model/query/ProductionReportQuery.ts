export interface ProductionReportQuery {
  planId?: number;
  bulkOrderId?: number;
  contractId?: number;
  customerId?: number;
  reportDateFrom?: string;
  reportDateTo?: string;
}