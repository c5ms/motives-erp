import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

export interface BulkBudgetItemDto {
  id?: number;
  version?: number;
  createAt?: string;
  updateAt?: string;
  budgetId?: number;
  bulkOrderId?: number;
  bulkOrder?: Partial<BulkOrderDto>;
  processingFee?: number;
  shippingFee?: number;
  managementFee?: number;
  otherFee?: number;
  totalCost?: number;
  unitPrice?: number;
  gp?: number;
  fabricFee?: number;
  accessoryFee?: number;
  fobCost?: number;
  commission?: number;
  tax?: number;
  unitProfit?: number;
}
