export interface BulkBudgetItemVo {
  id?: number;
  processingFee?: number | null;
  shippingFee?: number | null;
  managementFee?: number | null;
  otherFee?: number | null;
  fabricFee?: number | null;
  accessoryFee?: number | null;
  totalCost?: number | null;
  unitPrice?: number | null;
  gp?: number | null;
  fobCost?: number | null;
  commission?: number | null;
  tax?: number | null;
  unitProfit?: number | null;
}
