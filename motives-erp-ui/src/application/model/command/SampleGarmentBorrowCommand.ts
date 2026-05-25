import type { SampleGarmentBorrowLineCommand } from '@/application/model/command/SampleGarmentBorrowLineCommand.ts';

export interface SampleGarmentBorrowCommand {
  id?: number;
  borrowTarget?: string;
  warehouseId?: number;
  customerId?: number;
  factoryId?: number;
  supplierId?: number;
  borrower?: string;
  borrowDate?: string;
  reason?: string;
  returnDueDate?: string;
  items?: Array<SampleGarmentBorrowLineCommand>;
}
