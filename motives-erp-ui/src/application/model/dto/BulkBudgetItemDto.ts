import type BulkOrderDto from "./BulkOrderDto.ts";

export default interface BulkBudgetItemDto {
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
  totalFee?: number;
  gp?: number;
}
