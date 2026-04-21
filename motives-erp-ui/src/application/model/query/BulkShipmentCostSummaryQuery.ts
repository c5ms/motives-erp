export interface BulkShipmentCostSummaryQuery {
  customerId?: number;
  styleId?: number;
  submitDateStart?: string;
  submitDateEnd?: string;
  invoiceNo?: string;
  orderPo?: string;
}
