import type { BulkBudgetDto } from "@/application/model/dto/BulkBudgetDto"
import BulkBudgetStatus from "@/application/model/enums/BulkBudgetStatus.ts";

export default {

  canEdit(budget: BulkBudgetDto) {
    return !!budget?.id && (budget.status === BulkBudgetStatus.DRAFT.name || budget.status === BulkBudgetStatus.REVOKED.name);
  },

  canDelete(budget: BulkBudgetDto) {
    return !!budget.id && budget.status === BulkBudgetStatus.DRAFT.name;
  },

  canSubmit(budget: BulkBudgetDto) {
    return !!budget?.id && (budget.status === BulkBudgetStatus.DRAFT.name || budget.status === BulkBudgetStatus.REVOKED.name);
  },

  canRevoke(budget: BulkBudgetDto) {
    return !!budget?.id && budget?.status === BulkBudgetStatus.EFFECTIVE.name;
  },
};

