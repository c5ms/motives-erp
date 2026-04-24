export interface BulkShipmentCostSummaryQuery {
  customerId?: number;
  styleId?: number;
  costNo?: string;
  shipDateStart?: string;
  shipDateEnd?: string;
  invoiceNo?: string;
  orderPo?: string;
}
