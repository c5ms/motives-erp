import type { BulkBudgetItemDto } from '@/application/model/dto/BulkBudgetItemDto.ts';

export interface BudgetSaveCommand {
  item?: Partial<BulkBudgetItemDto>;
}
