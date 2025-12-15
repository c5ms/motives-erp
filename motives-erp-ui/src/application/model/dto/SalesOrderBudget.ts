export default interface SalesOrderBudget {
  processingFee?: number | null;
  materialFee?: number | null;
  shippingFee?: number | null;
  managementFee?: number | null;
  otherFee?: number | null;
  totalFee?: number | null;
  gp?: number | null;
}

