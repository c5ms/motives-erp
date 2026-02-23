import type { BulkOrderDto } from "./BulkOrderDto.ts";

export interface BulkBudgetItemDto {
  id?: number;
  version?: number;
  budgetId?: number;
  bulkOrderId?: number;
  bulkOrder?: BulkOrderDto;
  processingFee?: number;
  shippingFee?: number;
  managementFee?: number;
  otherFee?: number;
  fabricFee?: number;
  accessoryFee?: number;
  unitPrice?: number;
  totalCost?: number;
  gp?: number;
  fobCost?: number;
  commission?: number;
  tax?: number;
  unitProfit?: number;
}
