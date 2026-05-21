export interface PurchaseTestingFeeReportQuery {
  paymentMonthStart?: string;
  paymentMonthEnd?: string;
  deptId?: number;
  ownedCustomerId?: number;
  supplierId?: number;
  feeType?: string;
}
