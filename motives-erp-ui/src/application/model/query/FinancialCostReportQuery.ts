export interface FinancialCostReportQuery {
  customerId?: number;
  styleId?: number;
  shipDateStart?: string;
  shipDateEnd?: string;
  invoiceNo?: string;
  costNo?: string;
  orderPo?: string;
}
