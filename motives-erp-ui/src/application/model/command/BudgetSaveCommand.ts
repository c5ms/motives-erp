import type {SalesOrderBudget} from "../dto/SalesOrderBudget";

export interface BudgetSaveCommand {
  salesOrderId: number;
  budget: SalesOrderBudget;
}

