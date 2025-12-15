import type SalesOrderBudget from "../dto/SalesOrderBudget";

export default interface BudgetSaveCommand {
  salesOrderId: number;
  budget: SalesOrderBudget;
}

