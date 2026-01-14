import type BulkOrderBudget from "../dto/BulkOrderBudget.ts";

export default interface BudgetSaveCommand {
  bulkOrderId: number;
  budget: BulkOrderBudget;
}

