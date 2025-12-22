export default interface ProductionReportQuery {
  scheduleId?: number;
  planId?: number;
  salesOrderId?: number;
  contractId?: number;
  customerId?: number;
  styleNo?: string;
  reportDateFrom?: string;
  reportDateTo?: string;
}