import type BulkBudgetItemDto from "../dto/BulkBudgetItemDto.ts";

export default interface BudgetSaveCommand {
  item: BulkBudgetItemDto;
}

