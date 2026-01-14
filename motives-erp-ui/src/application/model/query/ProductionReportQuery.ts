export default interface ProductionReportQuery {
  scheduleId?: number;
  planId?: number;
  bulkOrderId?: number;
  contractId?: number;
  customerId?: number;
  styleNo?: string;
  reportDateFrom?: string;
  reportDateTo?: string;
}
