export default interface BulkOrderBudget {
  processingFee?: number | null;
  shippingFee?: number | null;
  managementFee?: number | null;
  otherFee?: number | null;
  fabricFee?: number | null;
  accessoryFee?: number | null;
  totalFee?: number | null;
  gp?: number | null;
  unitPrice?: number | null;
}

