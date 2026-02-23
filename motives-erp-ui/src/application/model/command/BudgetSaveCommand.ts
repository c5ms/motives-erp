import type { BulkBudgetItemDto } from "../dto/BulkBudgetItemDto"

export interface BudgetSaveCommand {
  item: BulkBudgetItemDto;
}

